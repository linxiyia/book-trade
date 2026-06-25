"""
Deploy to Baota server via panel API.
Attempts to login and upload files via BT panel API.
"""
import urllib.request
import urllib.error
import http.cookiejar
import json
import re
import os
import sys
import ssl

ssl._create_default_https_context = ssl._create_unverified_context

BT_URL = "http://120.79.23.209:8888"
USERNAME = "f54e563b"
PASSWORD = "2cad293a0894"

# Create cookie jar
cj = http.cookiejar.CookieJar()
opener = urllib.request.build_opener(
    urllib.request.HTTPCookieProcessor(cj),
    urllib.request.HTTPRedirectHandler()
)

def fetch(url, data=None, headers=None):
    req = urllib.request.Request(url, data=data, headers=headers or {})
    if not headers:
        req.add_header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
    try:
        resp = opener.open(req, timeout=15)
        return resp.read().decode("utf-8", errors="ignore"), resp.getcode()
    except urllib.error.HTTPError as e:
        return e.read().decode("utf-8", errors="ignore"), e.code

print("Step 1: Get login page...")
html, code = fetch(f"{BT_URL}/login")
print(f"  GET /login => {code}")

# Find the login JS module
js_urls = re.findall(r'src="(/static/js/login[^"]*)"', html)
print(f"  Found JS: {js_urls}")

for js_url in js_urls:
    js_content, js_code = fetch(f"{BT_URL}{js_url}")
    print(f"  GET {js_url} => {js_code}, size={len(js_content)}")
    if js_code == 200:
        # Search for API endpoints
        api_urls = re.findall(r'"([^"]*login[^"]*)"', js_content)
        print(f"  Login-related URLs: {api_urls}")
        # Also search for common patterns
        for pattern in [r'"/api/[^"]*"', r'"auth/[^"]*"', r'"/system/[^"]*"']:
            found = re.findall(pattern, js_content)
            if found:
                print(f"  API pattern '{pattern}': {found[:10]}")

# Try common login endpoints
print("\nStep 2: Try login endpoints...")
endpoints = [
    "/login",
    "/api/login",
    "/api/auth/login",
    "/system/login",
    "/api/v1/login",
    "/auth/login",
]

for ep in endpoints:
    resp, code = fetch(f"{BT_URL}{ep}",
        data=f"username={USERNAME}&password={PASSWORD}".encode(),
        headers={"Content-Type": "application/x-www-form-urlencoded",
                 "X-Requested-With": "XMLHttpRequest",
                 "Referer": f"{BT_URL}/login"})
    print(f"  POST {ep} => {code}: {resp[:100]}")
