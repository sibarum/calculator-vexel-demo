# Node editor on rails

The design the rebuild starts from. The current calculator puts a lot into a small space, often in an unfamiliar
format, and much of what it can do is hard to reach or hard to explain. The rebuild makes every feature a node with
stated inputs and outputs, and lays the nodes out for the person rather than asking them to.

Decided in conversation on 2026-11-20. What is still open is listed at the end; this file is carried into the new
repository with [retrospective.md](retrospective.md).

## The first run

Three nodes, already wired:

1. **Equation input**: a text field, with buttons for ω, θ, e, π, i, φ and √. Holds a cott-engine term; nothing
   else in the application parses. `==` is an equation to plot, `=` a definition.
2. **Equation formatter**, fed by the input: draws the term with the VexelRay typesetter, and exports it as SVG.
3. **Equation sampler**, fed by the input: turns the term into sampled data and features. **Show Preview** is on by
   default and draws the plot.

The sampler samples with `vexelray-gui-plot`'s reliable plotting, so its real output is enclosures (spans, breaks
at sparse poles, filled blocks at dense ones) plus `Landmarks` as the features. An array of points is an export
derived from that, never the primary output. The preview keeps the current plot's reading of a value: each order of
0 its own curve, 0·n green, ω·n amber, a curve standing on another dashed.

## Layout: a timeline with tracks

The person never places a node and never pans freely.

- **Columns are depth.** A node sits one column right of its deepest input.
- **Rows are tracks.** A node's first output continues its track; each further branch opens a new track below.
  Tracks are numbered in the order a depth-first walk finds them. A node with several inputs sits on the track of
  the first one found.
- **Adding a node never reorders the existing ones.** A new branch is added below the existing tracks. Every move
  is animated, as a curve on a cell.
- **The graph has no backward wires.** Loops are done by recursion over a template (below), so the layout is
  always acyclic.

## Moving

- **Clicking a node focuses it**, and it slides to the centre.
- **Left and right** follow the path: tracks top to bottom, each left to right. Because tracks are numbered by a
  depth-first walk, this is the depth-first order: going all the way left, then all the way right, reaches every
  node exactly once.
- **Up and down** move to the adjacent track, to the node nearest the current column, the same column first.
- **Unfocusing** returns every node to the same size. Moving still snaps the node moved to into the centre.

## Zoom levels

Discrete, like a video editor's timeline rather than an infinite board. The focused node is always legible.

| Level | Shows | A node is drawn as |
| --- | --- | --- |
| Focus | The focused node alone; its neighbours as labelled stubs at the edges; (+) | Full |
| Neighbourhood | The focused node and its direct inputs and outputs | Full, or a card |
| Pipeline | The whole graph; the focused node still full | Card: the term, a thumbnail |
| Overview | Everything, the same size, unfocused | Chip: icon and one line |

**Every node type supplies all of its renderings.** "What is your one-line summary?" is part of defining a node,
and doubles as the check that its purpose is clear. In the focused view, its inputs line up on the left and its
outputs on the right.

## Ports

- **Ports are typed**: an expression, sampled data, a typeset equation, a number, a template.
- **(+) on an output offers only the nodes that accept its type.** This is how a feature is found.
- **A node's ports can change while it runs, derived from what it is given.** A node that takes a template takes
  its ports from the template's signature, and changes them when the template changes.

## Templates

A template is a node graph with open inputs and outputs, passed on a wire like any other value. Its type is its
signature, such as `Template(Expression → Sampled data)`, so the typed-port rules above apply to it unchanged.

**Shown inside its node** as an embedded graph: its name and signature at a glance, a live miniature when the node
is focused. Clicking the miniature while the node is focused zooms into it. Inside, the rails, the tracks, the
arrow keys and the zoom levels all apply again. A breadcrumb (Pipeline › Sampler › Newton step) shows the depth,
and zooming out past the outermost level, or Esc, steps back out. Going in and coming out are zooms, not a change
of screen.

**Every template is ad hoc for now:** defined inside the node that holds it, and edited in place. The model leaves
room for saved templates, which come later with their own GUI:

- A template is a definition plus an optional reference to a saved one. Ad hoc means the reference is empty.
- A saved template opens to view first, with two ways to edit:
  - **Edit this instance**: the edit applies here only, and the reference is dropped.
  - **Edit the definition**: every instance is updated. The view says how many there are before the edit begins.

## Recursion

The only way to loop.

- **A recursion node** accepts a template whose inputs and outputs are the same types, and only such a template.
- **It wires itself.** Its ports are derived from the template's signature: the template's inputs, a recursion
  limit, and the template's outputs.
- **The recursion limit is a port.** It has a value set on the node, and a wire can replace it.
- **It returns the template's own output types**, from the last application. Recursion cannot change a type,
  because a template that could is not accepted.

## The document

The graph is what a person saves and opens, and it gets a file type. The current application already ships a
`calculator-file` icon.

## Open

- **Up or down with nothing near.** When the adjacent track has no node near this column (a branch that starts two
  columns further right), the proposal is to land on its nearest node rather than skip the track.
- **A signature change that breaks a wire.** When a template changes and a port derived from it changes type, a
  wire into or out of that port no longer fits. Deleting it loses work, so the proposal is to keep it, drawn
  broken, until the person fixes or removes it.
- **Three zoom levels or four.** The table has four; Neighbourhood may not earn its place.
- **What the sampler emits for two variables**, where the current application draws cells and a volume rather than
  spans.
- **The milestones.** The first is the three nodes, the tracks, the arrow keys and the zoom levels. Then templates
  and recursion, then the rest of the current application's features, each mapped to a node or dropped. A feature
  that fits no node is a design question, not something to cram into the nearest node.
