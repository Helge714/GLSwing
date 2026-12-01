# GLSwing 0.4.0 (unreleased)

- Track optional application resource identities retained by scoped Undo/Redo and nested transactions, including history eviction and reset.
- Delegate leaf view currency checks through the composite adapter, so registry changes can replace and restore unavailable-node views.
- Preserve selection and its primary model identity when registry changes rebuild node views.
- Give transparent and icon-only standard buttons a full-bounds hit area, independent of visible pixels.
- Add a reusable collapsible panel with a flat, left-aligned chevron header and standard keyboard/mouse activation.
- Refresh cached shortcut rows immediately after assigning, removing or resetting bindings, including Reset All.
- Keep disclosure headers transparent when hovered, focused or pressed; retain a constant text/chevron appearance and full-row picking.
