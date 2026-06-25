import urllib.request, re, ssl
ssl._create_default_https_context = ssl._create_unverified_context

req = urllib.request.Request("http://120.79.23.209:8888/login")
req.add_header("User-Agent", "Mozilla/5.0")
resp = urllib.request.urlopen(req, timeout=15)
html = resp.read().decode("utf-8", errors="ignore")

# Find all window.vite_public_* variables
for pattern in [
    r'window\.vite_public_\w+\s*=\s*[\'"]([^\'"]*)[\'"]',
    r'vite_public_\w+["\']?\s*[:=]\s*["\']([^"\']*)["\']',
]:
    matches = re.findall(pattern, html)
    if matches:
        print(f"Pattern: {pattern}")
        for m in matches:
            print(f"  Match: {m[:100]}")
        print()

# Find in inline scripts
scripts = re.findall(r'<script[^>]*>(.*?)</script>', html, re.DOTALL)
for i, s in enumerate(scripts):
    if 'vite_public' in s:
        print(f"=== Inline Script {i} ===")
        print(s[:2000])
        print("...")
