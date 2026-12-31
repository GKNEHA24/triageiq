import os
import sys

import requests

from reports import build_xml

BASE = os.environ.get("TRIAGEIQ_URL", "http://localhost:8080")
count = int(sys.argv[1]) if len(sys.argv) > 1 else 100

login = requests.post(f"{BASE}/api/v1/auth/login",
                      json={"username": "admin", "password": os.environ["TRIAGEIQ_PASSWORD"]})
login.raise_for_status()
headers = {"Authorization": "Bearer " + login.json()["accessToken"]}

for i in range(count):
    r = requests.post(f"{BASE}/api/v1/reports/upload", headers=headers,
                      data={"project": "seed"},
                      files={"file": (f"seed{i}.xml", build_xml(), "application/xml")})
    r.raise_for_status()
print(f"seeded {count} reports")
