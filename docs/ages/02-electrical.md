# Age II · Electrical

**Status** — Proposed. Depends on commissioning the Workshop.

The player advances from direct mechanical power to a reusable electrical grid. Workshop products become generator and machine parts. Electrical generation makes the first laboratory instruments, powered manufacturing, electronics, and basic transportation possible.

## First playable loop

1. Learn Electrical Fundamentals after Workshop commissioning. Use prior-age parts to assemble a starter generator, a short low-voltage cable run, and a power meter.
2. Connect a powered machine to the generator. The grid allocates power automatically and the meter shows generation, transfer, and load. Diagnose empty fuel, disconnection, and insufficient throughput.
3. Manufacture a basic circuit while the machine runs on the connected grid. Use the verified run and the manufactured component to commission the electrical infrastructure.

Choose one generation method and one powered recipe for the first implementation. Verify handling for split and merged connections, chunk boundaries, full buffers, and exposed NeoForge energy ports.

## Development order

1. Establish electrical endpoints, low-voltage transfer, native energy accounting, and the capability adapter.
2. Add one source, one cable, one load, and observable power metering.
3. Connect circuit manufacturing and the progression milestone.
4. Add early storage, protection, additional sources, and basic instruments based on playtests.
5. Establish the handoff to controlled machines, logistics, and basic computing.

Optional branches include fuel handling, charging, materials instrumentation, and local transportation. Keep backup mechanical processes useful where a small grid is impractical. [Energy](../systems/energy.md) · [Roadmap](../ROADMAP.md)
