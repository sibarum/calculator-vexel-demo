# Retrospective

What each milestone of **Calculator** showed when it was read back: the shapes in
[framework-notes.md](framework-notes.md) since the last one, what would stop each, what went wrong in how the work
was done, and what to keep. The notes are written one at a time, as each workaround is written. This file is the pass
over them, and it is where the framework takes its proposals from.

**When.** At the end of every milestone, before the next one starts, and always before a rebuild or an archive. A
milestone with no new findings gets one line saying so. The framework's `docs/developers/retrospective.md` has the
reasons and the full method.

**Never delete a section.** Newest milestone first. A rebuild carries this file over.

## How to write one

    ## Milestone name · 2026-10-22
    
    The count: N findings (FN-a to FN-b), how many of them architectural.
    
    ### The shapes
    | | The promise | What happened | How it looked |
    
    ### What would stop each
    1. One structural change per shape, numbered so a plan can cite it.
    
    ### My own mistakes
    What was trusted, what it turned out to be, and the rule that covers it.
    
    ### What to keep exactly as it is
    What carried the milestone, and why.

## Milestones

## 0.1.0 to 0.1.3, and the 0.2 port · 2026-11-20

Written before the rebuild into a node editor, and late: it covers two milestones that ended without one (0.1.2 on
2026-10-25 and 0.1.3 on 2026-11-15, the second including the move to the 0.2 stack), counted from the restart on
2026-10-07. **It was written by a fresh session from the notes and the git log, not by the sessions that built the
milestones**, so what each finding cost is inferred from the commits, and section 4 holds only what the log shows.
Whoever remembers the afternoons should add to it.

The count: 10 findings (FN-1 to FN-10), six of them since fixed upstream (FN-1 to FN-6), one of them
architectural (the second window, below). One more finding appears only in the log.

### The shapes

| | The promise | What happened | How it looked |
| --- | --- | --- | --- |
| **A rule written down but not enforced** (FN-2, FN-5, FN-6) | The javadoc or the theme says how a part must be used | A sample broke the rule and was copied (FN-2); the theme asked for a modifier the default shader lacked (FN-5); a menu was built and never presented (FN-6) | **A plausible picture.** The main window drew the settings tree from the first frame, with no exception; the icon just didn't thicken; the right click did nothing, silently. The costliest kind |
| **A second window is half a window** (FN-1, FN-4, FN-7, FN-10) | A named window is a window like the main one | It needed a `@MainThread` recipe to claim (FN-1), crashed the app a few frames after closing (FN-4), cannot be made after `TREE` (FN-7), and has no `Keymap` (FN-10) | FN-4 threw and was found at once. The others are workarounds that look like design: one explorer that a second pop-out replaces, chords no key button lists |
| **One version, two copies** (log only: `ce3303b`, `1aef164`, `d597d3c`, `044833a`) | The installer ships the version the pom builds | `installer.json` carries its own version, and after each release it was set by a one-line commit, four times | A stale installer version, caught each time before a release, but only by someone remembering |

FN-3 (a missing glyph), FN-8 (no 0.1 to 0.2 port guide) and FN-9 (`WheelEvent` has no pointer or notch count) fit no
shape and stay in the notes.

### What would stop each

1. **A rule that can't be broken silently.** A rule the framework documents is a check or a default, and a break
   of it says so once. This is what the upstream fixes did: `Windows` builds the second tree (FN-2), `FrameworkShader`
   carries what the standard widgets ask for (FN-5), and the first `menu` installs a presenter or reports that none
   is drawn (FN-6). Kept here as a confirmation rather than a new proposal: the shape has no open finding left.
2. **A window is a unit the framework owns.** Declared up front or opened at run time, each window owns its tree,
   bus, memory and `Keymap`. FN-1 and FN-4 are fixed. FN-7 is already in the framework's TODO under *A named window
   is half a window*; FN-10 belongs in the same entry.
3. **One copy of the version.** `installer.json` takes its version from the pom when the build reads it, or the
   build refuses a mismatch. The release preflight now writes it (`vexelray-dist`'s `DEPLOYING.md`, step 2), which
   is a fix in the procedure, not in the object.
4. **A milestone can't end without its retrospective.** See section 4: the release step, or the preflight, warns
   when `docs/retrospective.md` has no section dated after the last release tag.

### My own mistakes

From the log only (see the note at the top):

- **The retrospective was skipped twice.** The step was added on 2026-10-22, three days before 0.1.2. Neither 0.1.2
  nor 0.1.3 got one, though the 0.2 port alone added three findings. What was trusted: that a written rule is a
  habit. What it turned out to be: exactly the habit the framework's page says a step must replace. Rule: proposal 4,
  a step the release path checks.
- **A line was copied from a framework class that contradicted its own javadoc** (FN-2). `Popout` shared the host's
  bus; `Gui`'s javadoc forbids it. The sample was trusted over the documented rule. Rule: when a framework class
  and its docs disagree, the docs win, and the disagreement is a finding before it is a line of code.
- **One change was committed twice** (`f75f100` and `1a05685`, joined by the merge `0ec5579`), once with its body
  folded into the subject line. Two checkouts committed the same work. Rule: one checkout per branch at a time.

### What to keep exactly as it is

- **cott-engine owns the mathematics.** The application has not parsed a term since `f9573a8`, and the restart kept
  that. A node editor's input node holds a cott-engine term, and nothing else learns the grammar.
- **The plot's reading of a value.** A value is a series in 0: each order of 0 is a curve in its own colour, 0·n
  in green and ω·n in amber at the height of n, a curve standing on another is dashed, and the readout is written
  simplified (`c242e83` to `72234f1`). This is the visual vocabulary the sampler's preview should carry over
  unchanged.
- **Answers typeset as expressions** (`f8d4497`), the start of the formatter node.
- **The 0.2 shape: a `@View`, its `Messages`, and `@Job`s for anything slow** (`Evaluate`, `ChangeMode`). A node
  that computes is naturally a job, and the plot explorer's executor is the one 0.1 shape left (TODO).
- **Writing the note when the workaround is written.** Six of ten findings were fixed upstream within weeks,
  because each arrived as a candidate with its cost and its fix already named.

### Carried into the rebuild

Into the new application's `framework-notes.md`, marked 📋, to re-verify against the build it starts on:

- **FN-7**, windows made at run time: matters less on rails, where there is one window, unless a node pops out.
- **FN-8**, the port guide: not needed by a project generated on 0.2, but still owed to vexelray-maistro and
  vexelray-sim-physics.
- **FN-9**, `WheelEvent`: matters more, since zoom levels on the wheel are part of the design.
- **FN-10**, a `Keymap` per window: only if a second window comes back.

FN-3 is not carried: the standard set draws `≤` since 2026-11-16, so `SettingsWindow.label`'s `<=` is dropped
rather than copied.
