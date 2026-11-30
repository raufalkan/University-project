# HW3 – Integration Testing with JUnit 5 + Mockito

| File | Content |
|---|---|
| `HW3_Rapor.pdf` | Report (Turkish): call graph, pairs, mocks, cases, verify usage, test executions and source code |
| `callgraph.png` / `callgraph.dot` | Static call graph of the project's own packages, generated with java-callgraph (gousiosg) + Graphviz (also in `docs/`) |
| `test_cases.md` | Pairs, mocks and the case table (25 cases → 51 tests) |
| `counts.md` | Proof of counts (grep commands and their output) |
| `test_output.txt` | Full `mvn test` output and surefire report summary |

Tests: `src/test/java/ua/com/foxminded/task/homework/hw3/integration/`. Run them with `mvn test -Dtest='*PairTest'`.
