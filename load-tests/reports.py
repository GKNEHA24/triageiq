import random

MESSAGES = [
    "Timeout after {n}s",
    "File not found: /tmp/file{n}.txt",
    "Expected {n} but was {m}",
    "Connection refused on port {n}",
    "NullPointerException at line {n}",
]


def build_xml(tests=20):
    cases = []
    for i in range(tests):
        name = f"suite{i % 4}.Test{i}"
        fail_chance = 0.4 if i < 3 else 0.05  # tests 0-2 are flaky
        if random.random() < fail_chance:
            message = random.choice(MESSAGES).format(n=random.randint(1, 500), m=random.randint(1, 500))
            cases.append(f'<testcase classname="{name.rsplit(".", 1)[0]}" name="{name.rsplit(".", 1)[1]}"><failure message="{message}">trace</failure></testcase>')
        else:
            cases.append(f'<testcase classname="{name.rsplit(".", 1)[0]}" name="{name.rsplit(".", 1)[1]}"/>')
    return "<testsuite name=\"load\">" + "".join(cases) + "</testsuite>"
