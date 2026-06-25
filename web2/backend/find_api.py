import re, urllib.request, sys

# Fetch login page
req = urllib.request.Request("http://120.79.23.209:8888/login")
resp = urllib.request.urlopen(req, timeout=10)
html = resp.read().decode("utf-8")

# Find all script src
srcs = re.findall(r'src="([^"]+)"', html)
print("Script sources:")
for s in srcs:
    print(f"  {s}")

# Find all links
hrefs = re.findall(r'href="([^"]+)"', html)
print("\nLinks:")
for h in hrefs:
    print(f"  {h}")

# Find API calls
apis = re.findall(r'["\'](/api[^"\']+)["\']', html)
print("\nAPI paths:")
for a in apis:
    print(f"  {a}")
