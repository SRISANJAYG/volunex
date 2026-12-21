import json
import os
import pathlib
import shutil
import subprocess
import tempfile
import time
import urllib.error
import urllib.request

jar = str(next(pathlib.Path("target").glob("*.jar")).resolve())
java = (
    str(pathlib.Path(os.environ["JAVA_HOME"]) / "bin" / "java")
    if "JAVA_HOME" in os.environ
    else shutil.which("java")
)
checks = 0


def request(method, path, body=None, status=200):
    global checks
    data = None if body is None else json.dumps(body).encode()
    req = urllib.request.Request(
        "http://localhost:18080/api/" + path,
        data=data,
        method=method,
        headers={"Content-Type": "application/json"},
    )
    try:
        response = urllib.request.urlopen(req, timeout=10)
    except urllib.error.HTTPError as error:
        response = error
    result = json.loads(response.read())
    assert response.status == status, (method, path, response.status, result)
    checks += 1
    return result


def start(directory, log):
    process = subprocess.Popen(
        [java, "-jar", jar, "--server.port=18080"],
        cwd=directory,
        stdout=log,
        stderr=log,
    )
    for _ in range(90):
        try:
            urllib.request.urlopen("http://localhost:18080/api/profiles", timeout=2)
            return process
        except Exception:
            if process.poll() is not None:
                raise RuntimeError("Application exited; inspect log")
            time.sleep(1)
    process.terminate()
    raise RuntimeError("Startup timed out")


with tempfile.TemporaryDirectory(prefix="volunex-check-") as directory:
    with open("target/verification.log", "w") as log:
        process = start(directory, log)
        try:
            profile = {
                "name": "River Cleanup Collective",
                "email": "river-team@example.test",
                "mission": "Organizes riverside cleanups",
                "tags": ["environment"],
            }
            shift = {
                "title": "Riverside sorting shift",
                "description": "Saturday 09:00 at the east entrance",
                "tags": ["cleanup"],
            }
            owner = request("POST", "profiles", profile, 201)["id"]
            shift["ownerId"] = owner
            listing = request("POST", "listings", shift, 201)["id"]
            for route, body, identifier, tag, field in [
                ("profiles", profile, owner, "ENVIRONMENT", "mission"),
                ("listings", shift, listing, "CLEANUP", "description"),
            ]:
                assert len(request("GET", route)) == 1
                assert request("GET", f"{route}/{identifier}")["id"] == identifier
                assert request("PUT", f"{route}/{identifier}", body)["id"] == identifier
                expected = {**body, "id": identifier}
                assert request("GET", f"{route}/{identifier}") == expected
                before = request("GET", f"{route}/{identifier}")
                patched = request("PATCH", f"{route}/{identifier}", {field: "Changed"})
                assert patched == {**before, field: "Changed"}
                assert (
                    request("PATCH", f"{route}/{identifier}", {field: None}) == patched
                )
                assert len(request("GET", route + "/search?tag=" + tag)) == 1
                assert request("GET", route + "/search?tag=absent") == []
                assert request("GET", route + "/search?tag=" + tag[:3]) == []
                request("GET", route + "/999999", status=404)
                request("PUT", route + "/999999", body, status=404)
                request("PATCH", route + "/999999", {}, 404)
                request("GET", route + "/search?tag=", status=400)
                request("GET", route + "/search", status=400)
                request("POST", route, {}, 400)
                request("PUT", f"{route}/{identifier}", {}, 400)
                request("PATCH", f"{route}/{identifier}", {field: ""}, 400)
                request("PATCH", f"{route}/{identifier}", {"tags": []}, 400)
            request("POST", "profiles", {**profile, "email": "invalid"}, 400)
            request("POST", "listings", {**shift, "tags": [""]}, 400)
            request(
                "POST", "profiles", {**profile, "email": profile["email"].upper()}, 409
            )
            second = request(
                "POST", "profiles", {**profile, "email": "other@example.test"}, 201
            )["id"]
            request("PATCH", f"profiles/{second}", {"email": profile["email"]}, 409)
            request("PUT", f"profiles/{second}", profile, 409)
            assert request("GET", f"profiles/{second}")["email"] == "other@example.test"
            request("POST", "listings", {**shift, "ownerId": 999999}, 404)
            request("PATCH", f"listings/{listing}", {"ownerId": 999999}, 404)
            request("PUT", f"listings/{listing}", {**shift, "ownerId": 999999}, 404)
            assert len(request("GET", f"listings/by-owner/{owner}")) == 1
            assert request("GET", f"listings/by-owner/{second}") == []
            request("GET", "listings/by-owner/999999", status=404)
        finally:
            process.terminate()
            process.wait(timeout=30)
        process = start(directory, log)
        try:
            assert request("GET", f"profiles/{owner}")["mission"] == "Changed"
            assert request("GET", f"listings/{listing}")["description"] == "Changed"
        finally:
            process.terminate()
            process.wait(timeout=30)
print(f"Passed {checks} HTTP checks, including restart persistence.")
