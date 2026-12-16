"""Write a disposable corrupt or truncated COPY inside a TradingLab run."""
import argparse
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / ".lab-state"

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("mode", choices=("corrupt", "tail"))
    parser.add_argument("source", type=Path)
    args = parser.parse_args()
    if ROOT.is_symlink():
        parser.error("lab state root cannot be a symlink")
    absolute = args.source.resolve(strict=True)
    if not absolute.is_relative_to(ROOT.resolve()) or not absolute.is_file() or args.source.is_symlink():
        parser.error("source must be an owned lab fixture under .lab-state")
    if absolute.stat().st_size > 4 * 1024 * 1024:
        parser.error("use a fixture under 4 MiB")
    original = absolute.read_bytes()
    if len(original) < 2:
        parser.error("fixture too small")
    broken = bytearray(original)
    if args.mode == "corrupt":
        broken[len(broken) // 2] ^= 1
    else:
        del broken[-1:]
    output = absolute.with_name(absolute.name + "." + args.mode + ".copy")
    with output.open("xb") as handle:
        handle.write(broken)
    print(output)

if __name__ == "__main__":
    main()
