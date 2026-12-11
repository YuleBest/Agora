# Network Proxy

Open **Settings → Network Proxy** to route Agora's shared HTTP-client traffic through a configured proxy.

## Scope

The proxy can affect provider requests, model synchronization, web search, MCP over HTTP, update checks, and explicitly submitted rating/crash reports when those paths use the shared client. It does not transparently proxy:

- direct SSH connections
- local llama.cpp inference
- processes and networking inside the Alpine sandbox

The destination may still see traffic metadata, and the proxy operator can observe traffic according to the transport's encryption.

## HTTPS-only transport

**Settings → Network Proxy → Transport Security** carries the shipped **HTTPS only** switch, which is on by default. While it is on, every request to a non-loopback host must use `https://`; a cleartext `http://` provider, MCP server, speech, or search endpoint fails immediately with an explanation instead of sending data. Loopback addresses (`127.0.0.1`, `localhost`, `::1`) stay reachable because that traffic never leaves the device.

Turn the switch off to use LAN, Tailscale, or self-hosted `http://` endpoints. The credential rule applies in either mode: API keys are never sent over cleartext HTTP to a non-local host.

## Authentication and bypass

Configure the proxy type, host, port, optional username/password, and bypass rules accepted by the UI. Test the route before relying on it. A proxy password is included in an Agora export only if the secrets/API-key category is explicitly selected.

See [Privacy & Security](privacy.md).
