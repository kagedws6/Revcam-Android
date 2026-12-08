"""Audit ASCII/binary STL meshes. Geometry checks do not establish hardware fit."""
import argparse
import collections
import json
import math
import struct
from pathlib import Path


def inspect(path):
    points = []
    data = path.read_bytes()
    binary_count = struct.unpack_from('<I', data, 80)[0] if len(data)>=84 else 0
    if binary_count and len(data)==84+50*binary_count:
        for i in range(binary_count):
            values = struct.unpack_from('<12fH', data, 84+i*50)
            points.extend(tuple(round(v,6) for v in values[j:j+3]) for j in [3,6,9])
    for line in ([] if points else data.decode('ascii').splitlines()):
        values = line.split()
        if values[:1] == ['vertex']:
            point = tuple(round(float(v), 6) for v in values[1:])
            if len(point) != 3 or not all(math.isfinite(v) for v in point):
                raise ValueError(f'{path}: invalid vertex')
            points.append(point)
    if not points or len(points) % 3:
        raise ValueError(f'{path}: missing/incomplete triangles')
    edges = collections.defaultdict(list)
    neighbours = collections.defaultdict(set)
    volume = 0.0
    count = len(points)//3
    for i in range(count):
        a, b, c = points[i*3:i*3+3]
        if len({a, b, c}) != 3:
            raise ValueError(f'{path}: degenerate triangle')
        ab = [b[j]-a[j] for j in range(3)]
        ac = [c[j]-a[j] for j in range(3)]
        cross = [ab[1]*ac[2]-ab[2]*ac[1], ab[2]*ac[0]-ab[0]*ac[2], ab[0]*ac[1]-ab[1]*ac[0]]
        if sum(v*v for v in cross) < 1e-16:
            raise ValueError(f'{path}: zero area triangle')
        volume += (a[0]*(b[1]*c[2]-b[2]*c[1]) + a[1]*(b[2]*c[0]-b[0]*c[2]) + a[2]*(b[0]*c[1]-b[1]*c[0]))/6
        for u, v in [(a, b), (b, c), (c, a)]:
            edges[tuple(sorted([u, v]))].append((i, u, v))
    for pair in edges.values():
        if len(pair) != 2 or pair[0][1:] != tuple(reversed(pair[1][1:])):
            raise ValueError(f'{path}: open/non-manifold/inconsistently oriented edge')
        i, j = pair[0][0], pair[1][0]
        neighbours[i].add(j)
        neighbours[j].add(i)
    visited = set()
    pending = [0]
    while pending:
        i = pending.pop()
        if i in visited:
            continue
        visited.add(i)
        pending.extend(neighbours[i]-visited)
    if len(visited) != count:
        raise ValueError(f'{path}: detached pieces in exported part')
    if volume <= 0:
        raise ValueError(f'{path}: non-positive solid volume')
    low = [min(p[j] for p in points) for j in range(3)]
    high = [max(p[j] for p in points) for j in range(3)]
    if abs(low[2]) > 1e-5:
        raise ValueError(f'{path}: part is not resting at z=0')
    return dict(file=path.name, triangles=count, watertight_edges=True,
                consistent_orientation=True, connected_components=1,
                bounds_mm=[low, high], size_mm=[round(high[j]-low[j], 4) for j in range(3)],
                solid_volume_mm3=round(volume, 2), hardware_fit='NOT YET TESTED')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('meshes', nargs='+', type=Path)
    parser.add_argument('--report', type=Path)
    args = parser.parse_args()
    results = [inspect(p) for p in args.meshes]
    report = json.dumps(results, indent=2)+'\n'
    if args.report:
        args.report.write_text(report, encoding='utf-8')
    print(report)
