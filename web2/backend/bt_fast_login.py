"""Fast Baota login - minimize time between token fetch and submit."""
import urllib.request, urllib.parse, urllib.error, http.cookiejar
import json, re, hashlib, ssl, base64
from Crypto.PublicKey import RSA
from Crypto.Cipher import PKCS1_v1_5

ssl._create_default_https_context = ssl._create_unverified_context

BT_URL = "http://120.79.23.209:8888"
USERNAME = "f54e563b"
PASSWORD = "2cad293a0894"

cj = http.cookiejar.CookieJar()
opener = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(cj), urllib.request.HTTPRedirectHandler())

def http_get(url):
    req = urllib.request.Request(url)
    req.add_header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
    return opener.open(req, timeout=10).read().decode("utf-8", errors="ignore")

def http_post(url, data_dict, as_json=False):
    if as_json:
        data = json.dumps(data_dict).encode()
        ct = "application/json"
    else:
        data = urllib.parse.urlencode(data_dict).encode()
        ct = "application/x-www-form-urlencoded"
    req = urllib.request.Request(url, data=data)
    req.add_header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
    req.add_header("Content-Type", ct)
    req.add_header("X-Requested-With", "XMLHttpRequest")
    req.add_header("Referer", f"{BT_URL}/login")
    resp = opener.open(req, timeout=10)
    # Handle both JSON and string responses
    raw = resp.read().decode("utf-8", errors="ignore")
    try:
        return json.loads(raw)
    except:
        return {"status": False, "msg": raw[:200], "raw": raw}

def rsa_enc(data_str, pub_key_pem):
    key = RSA.import_key(pub_key_pem)
    cipher = PKCS1_v1_5.new(key)
    return base64.b64encode(cipher.encrypt(data_str.encode())).decode()

def login():
    # Quick fetch
    html = http_get(f"{BT_URL}/login")

    # Quick extract
    scripts = re.findall(r'<script[^>]*>(.*?)</script>', html, re.DOTALL)
    enc_key, login_token = None, None
    for s in scripts:
        if 'vite_public_encryption' in s:
            m = re.search(r'encryption["\']?\s*[:=]\s*["\']([^"\']{50,})["\']', s)
            if m: enc_key = m.group(1)
            m = re.search(r'login_token["\']?\s*[:=]\s*["\']([^"\']{5,50})["\']', s)
            if m: login_token = m.group(1)
            break

    if not enc_key or not login_token:
        print("FAIL: Could not extract keys")
        return None

    # Clean key
    enc_key = enc_key.replace("-----BEGIN PUBLIC KEY-----","").replace("-----END PUBLIC KEY-----","").strip()
    enc_key = f"-----BEGIN PUBLIC KEY-----\n{enc_key}\n-----END PUBLIC KEY-----"

    # Encrypt
    pwd_md5 = hashlib.md5(hashlib.md5(PASSWORD.encode()).hexdigest().encode()).hexdigest()
    user_md5 = hashlib.md5(hashlib.md5((USERNAME + login_token).encode()).hexdigest().encode()).hexdigest()

    enc_pwd = rsa_enc(pwd_md5, enc_key)
    enc_user = rsa_enc(user_md5, enc_key)

    # Submit - try JSON first, then form-urlencoded
    for use_json in [True, False]:
        resp = http_post(f"{BT_URL}/login", {
            "username": enc_user,
            "password": enc_pwd,
        }, as_json=use_json)
        print(f"  POST (json={use_json}): {resp.get('status')} - {resp.get('msg','')[:80]}")
        if resp.get("status") == True:
            return resp, cj
        if "超时" in resp.get("msg","") or "timeout" in resp.get("msg","").lower():
            # Token expired, need new page
            return resp, cj

    return resp, cj

# Main
print("Logging into Baota panel...")
result, cookies = login()

if result:
    print(f"Status: {result.get('status')}")
    print(f"Message: {result.get('msg', '')}")

    if result.get("status") == True:
        print("\n*** LOGIN SUCCESSFUL! ***")
        cookie_str = "; ".join([f"{c.name}={c.value}" for c in cookies])
        print(f"Session: {cookie_str[:100]}")

        # Try to add SSH key
        pubkey = "ssh-ed25519 AAAAC3NzaC1lZDI1NTE5AAAAIMZQE1pUQyltMhefh/QOwyYnCii5GbBcs8I6kuDOj0UJ 32731@xiyi"

        # Upload SSH key via API
        try:
            resp2 = http_post(f"{BT_URL}/public", {
                "name": "ssh",
                "fun": "add_ssh_key",
                "ssh_key": pubkey,
            })
            print(f"SSH key add result: {json.dumps(resp2, ensure_ascii=False)}")
        except Exception as e:
            print(f"SSH key add failed: {e}")

        # Save cookies for scp
        with open("C:/Users/32731/Desktop/web2/backend/bt_cookies.txt", "w") as f:
            f.write(cookie_str)
    else:
        print("\nLogin failed. Trying alternate approaches...")

        # Try different encryption approaches
        # Approach: maybe it needs hex/base64 encoding of MD5 before RSA
        for approach in ["hex", "raw"]:
            print(f"\nTrying {approach} encoding...")
            if approach == "hex":
                # Try: RSA(hex_md5(hex_md5(pwd)))
                pass
            # etc
else:
    print("Login returned no result")
