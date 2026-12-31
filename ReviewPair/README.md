# Two tests for joining a thirteen-square cover

These folders answer different questions about the same search for twelve black initial sites. We would especially appreciate a new enumeration by someone using their own implementation.

* [Join765](Join765) fixes the first 1,500 reads, leaves unused marks free anywhere and asks how much of O3 can match around one pose. It gives sharp finite extrema for three prefixes. The longest example agrees for 765 reads and later reaches a highway.
* [EightGate](EightGate) fixes ten black sites from a family of 1,365 bases. The last two may be anywhere. A score on one row or column limits where a permanent join could work. We test eight reference walks with no upper bound on the candidate arrival time.

The counts use different units. Do not add them. Neither result is a general lower bound on the number of marks needed for a cover.

## Common conventions and sources

We count turns from zero. A join requires the same position and incoming heading in the given coordinates. The eight references and checks build on [Core8plus4](https://github.com/Aussiemini/langton-spirals/tree/9e229f5898536cb5912f2aa437fbcaafb00adbe9/Core8plus4), [Detour28](https://github.com/Aussiemini/langton-spirals/tree/9e229f5898536cb5912f2aa437fbcaafb00adbe9/Detour28) and [LineRule](https://github.com/Aussiemini/langton-spirals/tree/9e229f5898536cb5912f2aa437fbcaafb00adbe9/LineRule). The period-104 test comes from [Pool12](https://github.com/Aussiemini/langton-spirals/tree/9e229f5898536cb5912f2aa437fbcaafb00adbe9/Pool12). We credit the earlier modulo-four work of Atharva Jillhewar, Hao Ke and Payden Miller. We make no priority claim.

We used OpenAI Codex (which we call Astra 6.3) for the search, argument, code, tests and write-up.
