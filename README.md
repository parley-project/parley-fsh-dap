# parley-fsh-dap

The [Debug Adapter Protocol](https://microsoft.github.io/debug-adapter-protocol/) for fsh scripts:
a hand-built data model, a debug adapter (the server, which runs and debugs a script with
[parley-fsh-debug](https://github.com/parley-project/parley-fsh-debug)) and a client for it. Fsh Studio
(the client side) and fshdb (the adapter side) are built on it.

It started as the TestMBean sandbox and was moved here in December 2026. JSON comes from parley-json-api
(`PlainJson`, with the parser in parley-json at run time); the line framing still comes from parley-dap, which is
otherwise untouched.

Everything is in `us.bringardner.fsh.dap`: `protocol`, `base`, `request`, `response`, `event`, `type`,
`server` and `client`.
