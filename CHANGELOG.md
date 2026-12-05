# Changelog

## 2.0.1 (unreleased)

First version: moved from the TestMBean sandbox (branch4). The data model, the adapter (initialize, launch,
breakpoints, stepping, stack, scopes, variables, evaluate, setVariable, source) and `DapClient` /
`AsyncDapClient`.

### Changed (2026-12-05: parley-json)

- JSON now comes from parley-json-api instead of parley-dap: `PlainJson` replaces parley-dap's `Json` and `JsonValues`,
  `JsonConvertible` replaces its `JsonValue`, and `JsonException` moved package. parley-dap is still used for `DapFraming`.
- A `Double` is now written with its decimal point (`5.0`, not `5`). The model uses `Long` for ids and lines, so nothing in it changes.

### Fixed (2026-12-05: setExpression on fsh's own variables)

- `setExpression` now sets one of fsh's own variables (the environment's, the shell's such as IFS) as well as the script's: it was only
  looking in the Script scope and said "There is no variable ... there".

### Added (2026-12-05: the statement Step Into stopped at)

- When Step Into stops at one statement of a line that has several (`x=1; y=2; z=3`), the top stack frame covers just that
  statement: `column` is its start and `endLine`/`endColumn` its end (just past it), as the engine's `DebugSession.pausedStatement` says.
  Any other stop (a breakpoint, Step Over, entry) still has no `endColumn`: the whole line.

### Added (2026-12-04: restart a hosted script)

- `restart` also works for a script a host made (fshdb --listen): `DebuggeeHost.restart(session)` makes the script again on
  the host's console (`Debuggee.forRestart()`: the script read again, stopped before its first statement, with the breakpoints and
  data breakpoints), the debugger goes on with it and the old one ends without an event. Until now it answered `cannotRestart` (1014).

### Added (2026-12-04: launching server)

- `LaunchingServer`: listens on a socket and gives every debugger that connects its own launching adapter, so each debugger
  `launch`es and debugs its own script (and `restart`s it). Closing the server ends the scripts it launched. `fshdb --serve` uses it.

### Added (2026-12-04: attach)

- A script a host made (fshdb --listen) can be debugged: `Debuggee` can be made without a `launch` (`new Debuggee(settings, in, stdout, stderr)`),
  with the host's console (what the script writes also goes to the debugger as `output` events), and `DebuggeeHost` holds it for
  debuggers to `attach` to, one at a time, over its own listening socket. `disconnect` without `terminateDebuggee` leaves the script
  running. `launch` on a host's adapter answers `useAttach` (1013), `attach` with nothing hosted `nothingToAttach` (1011) and a second
  debugger `debuggerAttached` (1012). `configurationDone` starts a script the host did not start, and is just answered for one that runs.
- `loadedSources` answers the script (and `threads`, `source` can be asked before `attach`, about the host's script), and the
  capability is on, so `fshdb --attach` can tell which script a `--listen` runs.
