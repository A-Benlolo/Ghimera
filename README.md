# Ghimera

> Symbolic execution for Ghidra’s PCode, powered by Z3.

**NOTE**: This extension is a work in progress. Crashes and unintended behavior should be expected. Do not rely on it for critical analysis without validating results.

---

## Overview

Ghimera is a symbolic execution engine integrated into Ghidra, operating directly on PCode to solve for register values using Z3. It provides a controlled environment for exploring execution paths, building constraints, and recovering inputs or states that satisfy specific conditions.

By working at the PCode level, Ghimera remains architecture-agnostic while leveraging Ghidra’s intermediate representation for analysis.

---

## Features

The Ghimera Manager provides the following capabilities:

- Assign registers as **concrete** or **symbolic**
- Define **start** and **target** addresses for execution
- Configure execution limits:
  - Maximum repeated instruction execution *(not yet enforced)*
  - Maximum fork depth *(not yet enforced)*
- Automatically **solve for a register value** upon reaching the target address using Z3

---

## How It Works

Ghimera performs symbolic execution over PCode instructions:

1. Execution begins at a user-defined start address
2. Registers are initialized as symbolic or concrete
3. Execution proceeds while:
   - Tracking constraints
   - Forking on conditional branches
4. Paths are explored until the target address is reached
5. Accumulated constraints are passed to Z3 to solve for the desired register

This allows recovery of inputs, keys, or internal states without brute force.

---

## Example Use Cases

- Recovering input values that satisfy program checks
- Solving crackmes and CTF challenges
- Analyzing obfuscated control flow
- Exploring execution paths without full emulation

---

## Interface

<p align="center">
  <img src="img/GhimeraManager_Window.png" />
</p>

---

## Installation

1. Build the extension using Ghidra’s extension framework
2. Import the extension into Ghidra:
   - `File → Install Extensions`
3. Restart Ghidra
4. Open the **Ghimera Manager** from the tool window

---

## Limitations

- Execution limits (instruction repeat, fork depth) are **not currently enforced**
- Path explosion can occur on complex binaries
- Limited handling of certain PCode operations and edge cases
- Minimal safety checks for now - invalid configurations may crash the engine

---

## Design Notes

- Operates entirely on **PCode**, not raw assembly
- Uses **Z3** as the constraint solver backend
- Designed for **clarity and control**, not stealth or obfuscation resistance

---

## Roadmap

- Enforce execution limits
- Improve constraint modeling and solver efficiency
- Expand PCode instruction coverage
- Add better diagnostics and debugging tools
- Improve UI/UX within Ghidra

---

## Disclaimer

This project favors function over polish. Expect rough edges. It is intended as a practical tool and a foundation for further development rather than a finished product.
