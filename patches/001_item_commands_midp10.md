# Patch 001 — replace MIDP 2.0 ItemCommandListener

## Scope
Only the image-selection UI used by `aJ.a(int, String, String, String, String, String, Vector, int)`.

## Existing MIDP 2.0 behavior
- `aI` implements both `CommandListener` and `ItemCommandListener`.
- `aJ` creates `ImageItem` objects with the 5-argument MIDP 2.0 constructor.
- Each image receives a default command and `setItemCommandListener(aI)`.
- Selecting an image appends its alt-text to TextField `aJ.t`, then returns to Form `aJ.s`.

## MIDP 1.0 replacement
Replace the clickable `ImageItem` grid/form with a MIDP 1.0 `List`.

For every object in the Vector:
1. Read the existing image from `be.b` / `bB.b`.
2. Read the existing text/token from `be.a` / `bB.a`.
3. Append one List entry with that text and image.
4. Store the text/token in a parallel Vector so the selected index maps back to the value to append.

Use only `CommandListener`.
On List.SELECT_COMMAND:
- get `list.getSelectedIndex()`
- append the mapped token to `aJ.t`
- return to `aJ.s`

On BACK:
- return to `aJ.s`

## MIDP 2.0 APIs removed by this patch
- `ItemCommandListener`
- `Item.setDefaultCommand()`
- `Item.setItemCommandListener()`
- MIDP 2.0 5-argument `ImageItem` constructor

## Why List
MIDP 1.0 supports `List`, images in choices, `CommandListener`, and `List.SELECT_COMMAND`. This keeps the original selection function without needing clickable Items.

## Status
Design complete. Bytecode/source patch not yet applied.
