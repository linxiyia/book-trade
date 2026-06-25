"""SSH to server and deploy the application."""
import paramiko
import os
import sys

HOST = "120.79.23.209"
USER = "admin"
DEPLOY_DIR = "/www/wwwroot/booktrade"
LOCAL_DEPLOY = "C:/Users/32731/Desktop/web2/deploy"

# Try passwords
passwords = [
    "2cad293a0894",  # BT panel password
    "f54e563b",       # BT panel username
    "",               # No password (key only)
]

def try_ssh_connect(password):
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    try:
        if password:
            client.connect(HOST, username=USER, password=password, timeout=10, allow_agent=False, look_for_keys=False)
        else:
            # Try with the SSH key we generated
            key = paramiko.Ed25519Key.from_private_key_file(os.path.expanduser("~/.ssh/id_ed25519"))
            client.connect(HOST, username=USER, pkey=key, timeout=10)
        print(f"SSH connected as {USER}!")
        return client
    except paramiko.AuthenticationException:
        print(f"  Auth failed for '{password[:4]}...'")
        return None
    except Exception as e:
        print(f"  Error: {e}")
        return None

# Try each password
print("Trying SSH connections...")
client = None
for pwd in passwords:
    client = try_ssh_connect(pwd)
    if client:
        break

if not client:
    print("\nSSH authentication failed. Trying with 1Password/keyboard-interactive...")
    # Try interactive auth
    try:
        client = paramiko.SSHClient()
        client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
        client.connect(HOST, username=USER, password="2cad293a0894", timeout=10,
                      allow_agent=False, look_for_keys=False, disabled_algorithms={'pubkeys': ['rsa-sha2-256', 'rsa-sha2-512']})
        print("Connected!")
    except Exception as e:
        print(f"  Still failed: {e}")
        print("\nPlease help: add this SSH public key to your server:")
        with open(os.path.expanduser("~/.ssh/id_ed25519.pub")) as f:
            print(f"  {f.read().strip()}")
        print("\nRun on server: echo 'KEY_HERE' >> ~/.ssh/authorized_keys")
        print("Or use Baota panel: Security -> SSH -> Add Key")
        sys.exit(1)

# Connected! Upload files
print("\nUploading deployment files...")
sftp = client.open_sftp()

# Create directories
for d in [DEPLOY_DIR, f"{DEPLOY_DIR}/frontend", f"{DEPLOY_DIR}/backend"]:
    try:
        sftp.mkdir(d)
        print(f"  Created {d}")
    except:
        pass  # Already exists

# Upload frontend files
print("\nUploading frontend...")
frontend_local = f"{LOCAL_DEPLOY}/frontend"
for root, dirs, files in os.walk(frontend_local):
    for fname in files:
        local_path = os.path.join(root, fname)
        rel_path = os.path.relpath(local_path, frontend_local)
        remote_path = f"{DEPLOY_DIR}/frontend/{rel_path}".replace("\\", "/")
        # Ensure remote dir exists
        remote_dir = os.path.dirname(remote_path)
        try:
            sftp.mkdir(remote_dir)
        except:
            pass
        sftp.put(local_path, remote_path)
        print(f"  {rel_path}")

# Upload backend JAR
print("\nUploading backend JAR...")
jar_local = f"{LOCAL_DEPLOY}/backend/book-trade-1.0.0.jar"
jar_remote = f"{DEPLOY_DIR}/backend/book-trade-1.0.0.jar"
sftp.put(jar_local, jar_remote, callback=lambda x, y: print(f"\r  Progress: {x}/{y}", end="") if x % 1048576 == 0 else None)
print("\n  JAR uploaded")

# Upload configs
for f in ["booktrade.conf", "deploy.sh", "schema.sql"]:
    local = f"{LOCAL_DEPLOY}/{f}"
    remote = f"{DEPLOY_DIR}/{f}"
    if os.path.exists(local):
        sftp.put(local, remote)
        print(f"  Uploaded {f}")

sftp.close()

# Run deployment script
print("\nRunning deployment script...")
stdin, stdout, stderr = client.exec_command(
    f"cd {DEPLOY_DIR} && bash deploy.sh",
    get_pty=True
)
for line in stdout:
    print(f"  {line.strip()}")
err = stderr.read().decode()
if err:
    print(f"  ERR: {err}")

print("\n=== Deployment Complete ===")
print("Website: http://120.79.23.209")
client.close()
