# Ghimera

**NOTE**: This extension is a work in progess. Crashes, undesirable behavior, etc. will happen; be careful to ensure a feasible task has been assigned before starting the engine.

A symbolic execution engine for Ghidra's PCode to solve for register values using Z3.

Using a new Ghimera Manager window, the following can be performed:

- Assign registers concrete values or leave them as symbolic.
- Define a start and target address for symbolic execution.
- Define maximum repeated execution of any given instruction (not currently enforced).
- Define maximum fork depth (not currently enforced).
- Assert one register value to be solved using Z3 after reaching the target address.

<p align="center"> <img src="https://github.com/A-Benlolo/Ghimera/blob/main/img/GhimeraManager_Window.png?raw=true"/> </p>
