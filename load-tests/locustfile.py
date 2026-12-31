import os

from locust import HttpUser, between, task

from reports import build_xml

PASSWORD = os.environ["TRIAGEIQ_PASSWORD"]


class ApiUser(HttpUser):
    wait_time = between(0.5, 2)

    def on_start(self):
        response = self.client.post("/api/v1/auth/login",
                                    json={"username": "admin", "password": PASSWORD},
                                    name="POST /auth/login")
        response.raise_for_status()
        self.headers = {"Authorization": "Bearer " + response.json()["accessToken"]}

    @task(3)
    def list_failures(self):
        self.client.get("/api/v1/failures", headers=self.headers, name="GET /failures")

    @task(3)
    def failure_groups(self):
        self.client.get("/api/v1/failure-groups", headers=self.headers, name="GET /failure-groups")

    @task(2)
    def flaky_tests(self):
        self.client.get("/api/v1/flaky-tests", headers=self.headers, name="GET /flaky-tests")

    @task(1)
    def upload_report(self):
        self.client.post("/api/v1/reports/upload", headers=self.headers,
                         data={"project": "load"},
                         files={"file": ("load.xml", build_xml(), "application/xml")},
                         name="POST /reports/upload")
