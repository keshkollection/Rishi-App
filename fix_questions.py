#!/usr/bin/env python3
"""One-time upgrade of questions.json: every question with under 4 options gets 4 and a stem
that does not contain the answer. Writes question_renames.json so saved mistakes survive."""
import json, random, os
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
A = f"{ROOT}/app/src/main/assets/"
q = json.load(open(A + "questions.json"))
rows = [l.rstrip("\n").split("|") for l in open(f"{ROOT}/tools/distractors.txt", encoding="utf-8") if l.strip()]
short = [x for x in q if len(x[3]) < 4]
facts = list(dict.fromkeys(x[3][x[4]] for x in short))
assert len(rows) == len(facts), (len(rows), len(facts))
# "|q₁q₂|" style bars inside a statement would split a row, so rejoin them by marker
data = {}
for fact, row in zip(facts, rows):
    assert len(row) == 4, (fact, row)
    assert fact not in row[1:] and len(set(row[1:])) == 3, fact
    data[fact] = row
STEMS = {1: "Which statement about {t} is correct?", 2: "{c}: pick the accurate statement on {t}.", 3: "Revising {t}: which of these is true?"}
renames, used = {}, {x[2] for x in q}
for x in short:
    n, old, fact = len(x[3]), x[2], x[3][x[4]]
    topic, *wrong = data[fact]
    wrong = [w.replace("abs(q₁+q₂)", "|q₁+q₂|").replace("abs(q)", "|q|") for w in wrong]
    stem = STEMS[n].format(t=topic, c=x[1])
    if stem in used: stem = f"{stem} ({x[1]})"
    i = 2
    while stem in used: stem = f"{STEMS[n].format(t=topic, c=x[1])} ({x[1]}, set {i})"; i += 1
    used.add(stem)
    options = [fact] + wrong
    random.Random(stem).shuffle(options)
    x[2], x[3], x[4] = stem, options, options.index(fact)
    renames[old] = stem
assert all(len(x[3]) == 4 and len(set(x[3])) == 4 for x in q)
assert len({x[2] for x in q}) == len(q)
json.dump(q, open(A + "questions.json", "w"), ensure_ascii=False, separators=(",", ":"))
json.dump(renames, open(A + "question_renames.json", "w"), ensure_ascii=False, separators=(",", ":"))
print(len(renames), "questions upgraded;", len(q), "total")
