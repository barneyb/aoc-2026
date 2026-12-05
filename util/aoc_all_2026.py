import os
import re
import subprocess
import sys
import tempfile


def kotlin_dir():
    return os.path.join(os.path.dirname(__file__), "..")


def intcode_dir():
    return os.path.join(os.path.dirname(__file__), "../intcode-2026")


def _proc(command, working_dir, input=None):
    return subprocess.run(
        command,
        cwd=working_dir,
        input=input,
        text=True,
        capture_output=True,
    )


def _gradle(args, input=None):
    return _proc(
        ["./gradlew", "--quiet", ":run", f"--args={args}"],
        kotlin_dir(),
        input,
    )


def support():
    proc = _gradle("list")
    return support2026(proc)


def support2026(proc) -> Any:
    return [(int(y), int(d))
            for (y, d) in [line.split('\t')[:2]
                           for line in proc.stdout.strip().splitlines()]]


def solve(year, day, data):
    proc = _gradle(f"solve -p {year} {day}", data)

    part_a = None
    part_b = None
    nanos = None
    for line in proc.stdout.strip().splitlines():
        if "\t" not in line:
            continue
        (label, value) = line.split("\t")[:2]
        if label == "PART_A:":
            part_a = value
        elif label == "PART_B:":
            part_b = value
        elif label == "NANOS :":
            nanos = int(value)
    return part_a, part_b, nanos


intcodes = {
    (2015, 1): "src/not_quite_lisp.ints",
    (2017, 1): "src/inverse_captcha.ints",
}


def support_intcode():
    _proc(["./install.sh"], intcode_dir())
    return intcodes.keys()


def solve_intcode(year, day, data):
    src = intcodes[(year, day)]
    # assemble
    _proc(["./intcodec", src, "bin/a.int"],
          intcode_dir(),
          data)
    # execute
    proc = _proc(["./intcode", "--timed", "--ascii", "bin/a.int"],
                 intcode_dir(),
                 data)

    part_a = None
    part_b = None
    for line in proc.stdout.strip().splitlines():
        match = re.search(r"^AB:  \{ (\d+), (\d+), \}$", line.strip())
        if match:
            part_a = int(match.group(1))
            part_b = int(match.group(2))
            break
        match = re.search(r"^A:  \{ (\d+), \}$", line.strip())
        if match:
            part_a = int(match.group(1))
            continue
        match = re.search(r"^B:  \{ (\d+), \}$", line.strip())
        if match:
            part_b = int(match.group(1))
    nanos = None
    for line in proc.stderr.strip().splitlines():
        if line[:7] == "[NANOS[":
            nanos = int(line[7:].split("]")[0])
    return part_a, part_b, nanos


def _claude(args, input=None):
    return _proc(["./goatlog.py", *args], "/private/tmp/goatlog", input)


def support_claude():
    proc = _claude(["list"])
    return support2026(proc)


def solve_claude(year, day, data):
    proc = _claude(["run", str(year), str(day)], data)
    if proc.returncode != 0:
        return None, None, None
    (part_a, part_b, nanos) = proc.stdout.splitlines()[:3]
    return part_a or None, part_b or None, int(nanos)


modes = {
    "intcode": (support_intcode, solve_intcode),
    "claude": (support_claude, solve_claude),
}


def main() -> int:
    args = sys.argv[1:]
    if len(args) < 1 or args[0] == "-h" or args[0] == "--help":
        return help()
    (do_support, do_solve) = (support, solve)
    if args[0] in modes:
        (do_support, do_solve) = modes[args[0]]
        args = args[1:]
        if len(args) < 1:
            return help()
    cmd = args[0]
    if cmd == "support":
        print(do_support())
    elif cmd == "solve":
        if len(args) < 4:
            return help()
        y = int(args[1])
        d = int(args[2])
        data = args[3]
        print(do_solve(y, d, data))
    else:
        return f"Unknown '{cmd}' command"


def help():
    print("Usage: [ intcode | claude ] ( support | solve <year> <day> <input>)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
