"""
Baota panel login via Python.
Handles RSA encryption and submits login form.
"""
import urllib.request
import urllib.error
import http.cookiejar
import json
import re
import hashlib
import ssl
import sys
import os

ssl._create_default_https_context = ssl._create_unverified_context

BT_URL = "http://120.79.23.209:8888"
USERNAME = "f54e563b"
PASSWORD = "2cad293a0894"

cj = http.cookiejar.CookieJar()
opener = urllib.request.build_opener(
    urllib.request.HTTPCookieProcessor(cj),
    urllib.request.HTTPRedirectHandler()
)

def http_get(url):
    req = urllib.request.Request(url)
    req.add_header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
    resp = opener.open(req, timeout=15)
    return resp.read().decode("utf-8", errors="ignore")

def http_post(url, data, content_type="application/x-www-form-urlencoded"):
    if isinstance(data, dict):
        data = json.dumps(data).encode()
        content_type = "application/json"
    elif isinstance(data, str):
        data = data.encode()
    req = urllib.request.Request(url, data=data)
    req.add_header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
    req.add_header("Content-Type", content_type)
    req.add_header("X-Requested-With", "XMLHttpRequest")
    req.add_header("Referer", f"{BT_URL}/login")
    try:
        resp = opener.open(req, timeout=15)
        return resp.read().decode("utf-8", errors="ignore"), resp.getcode()
    except urllib.error.HTTPError as e:
        return e.read().decode("utf-8", errors="ignore"), e.code

# Step 1: Get login page to extract encryption key and token
print("Step 1: Getting login page...")
html = http_get(f"{BT_URL}/login")

# Extract the encryption public key and login token from the HTML
# They're usually set via inline script or in a JSON config
encryption_key = None
login_token = None

# Look for vite_public_encryption and vite_public_login_token
enc_match = re.search(r'encryption["\']?\s*[:=]\s*["\']([^"\']{50,})["\']', html)
token_match = re.search(r'login_token["\']?\s*[:=]\s*["\']([^"\']{5,50})["\']', html)

print(f"  Encryption found: {bool(enc_match)}")
print(f"  Token found: {bool(token_match)}")

if enc_match:
    encryption_key = enc_match.group(1)
    print(f"  Key: {encryption_key[:50]}...")
    # Fix the key for JSEncrypt format
    encryption_key = "-----BEGIN PUBLIC KEY-----\n" + encryption_key + "\n-----END PUBLIC KEY-----"

if token_match:
    login_token = token_match.group(1)
    print(f"  Token: {login_token}")

# If not found in HTML, try to find the config endpoint
if not encryption_key:
    print("  Searching for config in static files...")
    # Try to find the config in the login JS
    login_js = http_get(f"{BT_URL}/static/js/login.js?v=1760490724")
    # Look for the encryption key pattern
    keys = re.findall(r'["\']([A-Za-z0-9+/=]{100,})["\']', login_js)
    if keys:
        encryption_key = keys[0]
        print(f"  Found key in JS: {encryption_key[:50]}...")

# If still not found, check if there's a config API
if not encryption_key:
    print("  Checking /public config API...")
    try:
        config_resp = http_get(f"{BT_URL}/public?name=panel&fun=get_config")
        print(f"  Config response: {config_resp[:200]}")
    except Exception as e:
        print(f"  Config API failed: {e}")

# Try to find the window globals embedded in the page
scripts = re.findall(r'<script[^>]*>(.*?)</script>', html, re.DOTALL)
for script in scripts:
    if 'vite_public_encryption' in script:
        print(f"  Found encryption in inline script")
        enc_val = re.search(r'vite_public_encryption["\']?\s*[:=]\s*["\']([^"\']+)["\']', script)
        token_val = re.search(r'vite_public_login_token["\']?\s*[:=]\s*["\']([^"\']+)["\']', script)
        if enc_val:
            encryption_key = enc_val.group(1)
            print(f"  Key: {encryption_key[:50]}...")
        if token_val:
            login_token = token_val.group(1)
            print(f"  Token: {token_val.group(1)}")

# Step 2: Try password-based login (non-RSA)
print("\nStep 2: Trying login methods...")

# Method 1: Try without RSA
resp, code = http_post(f"{BT_URL}/login", f"username={USERNAME}&password={PASSWORD}")
print(f"  Direct POST /login: {code} - {resp[:100]}")

# Method 2: Try MD5 hash (some older Baota versions use this)
md5_pass = hashlib.md5(PASSWORD.encode()).hexdigest()
resp, code = http_post(f"{BT_URL}/login", f"username={USERNAME}&password={md5_pass}")
print(f"  MD5 POST /login: {code} - {resp[:100]}")

# Method 3: Try via /public API
resp, code = http_post(f"{BT_URL}/public",
    f"name=user&fun=login&username={USERNAME}&password={PASSWORD}")
print(f"  /public API: {code} - {resp[:200]}")

# Method 4: Try with JSON body
resp, code = http_post(f"{BT_URL}/login", {"username": USERNAME, "password": PASSWORD})
print(f"  JSON POST /login: {code} - {resp[:100]}")

# Check cookies
print(f"\n  Cookies: {[c.name for c in cj]}")
