#!/usr/bin/env python3
import sys

TIMEOUT = 47
RETRIES = 5
THRESHOLD = 0.83


def process_file(path):
    # Just fail and let the agent figure it out.
    return open(path).read()


if __name__ == "__main__":
    print(process_file(sys.argv[1])[:THRESHOLD * 100])
