# Guidelines: Working with docs/tasks.md

This document defines how to use and maintain the implementation task list at docs/tasks.md. Keep these rules so the task list remains stable, merge-friendly, and easy to track over time.

Scope: Only instructions for working with docs/tasks.md are covered here.


## Purpose of docs/tasks.md
- Acts as the authoritative roadmap for implementing the Ketris game.
- Provides numbered top-level tasks with checkbox subtasks to track progress.
- Serves as a living document updated as work is completed or planned.


## Allowed changes
- Toggle subtask checkboxes from "- [ ]" to "- [x]" when completed.
- Add short, non-intrusive end-of-line notes after a subtask, e.g. “(PR #12, 2025-09-16)”.
- Add new checkbox subtasks under the appropriate top-level task when you need to break work down further.
- Append new top-level tasks at the very end of the list if new scope is required.
- Add clarifying wording to an existing line without changing its intent.


## Changes to avoid
- Do not renumber existing top-level tasks. Preserve their numeric identifiers.
- Do not reorder top-level tasks. If priorities change, note it rather than moving items.
- Do not delete tasks (even if completed). Historical context is valuable.
- Do not substantially change the meaning of an existing task line. Instead, add a new task and mark the old one as superseded (see below).
- Avoid heavy reformatting that causes noisy diffs. Keep one checkbox per line.


## Checkbox and formatting conventions
- Subtasks must use Markdown checkboxes exactly as "- [ ]" or "- [x]" followed by a single space and the text.
- Keep one checkbox per line; avoid wrapping mid-line where possible.
- Indent subtasks by two spaces under their numbered top-level task, matching the existing style.
- Trailing notes should be in parentheses, e.g., "(PR #23)" or "(Done: 2025-09-16)".


## Completing work
- When a subtask is done, change "- [ ]" to "- [x]".
- Optionally add a short note with PR/commit reference and/or date at the end of the line.
- If only part of a subtask is complete, split it into multiple subtasks and mark the finished ones.


## Adding new items
- New subtasks: add under the most relevant top-level task, keeping alphabetical/logical grouping if obvious.
- New top-level tasks: append at the end with the next integer number and a concise title; include initial checkbox subtasks.
- If a task becomes obsolete or replaced, leave the old line in place and append “(superseded by N)” where N is the new task number.


## Milestones section
- The Milestones section aggregates progress across groups. Mark a milestone checkbox only when its described scope is fully achieved.
- Do not remove or renumber milestones. Add new milestones at the end, if needed.


## Merge-conflict guidance
- If two branches change the same checkbox, prefer the more complete state (i.e., "[x]" wins over "[ ]").
- Combine non-conflicting end-of-line notes, keeping dates/PR references if both are useful.
- Never resolve by deleting tasks or renumbering.


## Commit and PR etiquette
- Use focused commits for task list changes. Suggested prefix: `docs(tasks):`.
  - Examples:
    - `docs(tasks): check off 9.3 Render active piece and ghost piece (PR #12)`
    - `docs(tasks): add subtasks for 7.2 input repeat timing`
- In PR descriptions, reference the task numbers you changed (e.g., “Updates 9.1, 9.3”) and link to relevant code changes.


## Quick checklist before you commit changes to docs/tasks.md
- You only toggled checkboxes, added new lines, or made minor clarifications. No renumbering or deletions.
- One checkbox per line; indentation and spacing match existing style.
- Notes are brief and at the end in parentheses.
- New top-level tasks, if any, were appended at the bottom with the next number.


## Example
Before:

- [ ] Render active piece and ghost piece

After:

- [x] Render active piece and ghost piece (PR #12, 2025-09-16)


## File locations
- Task list: docs/tasks.md
- These guidelines: .junie/guidelines.md
