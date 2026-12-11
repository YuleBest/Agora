# Network Proxy

Open **Settings → Network Proxy** to route Agora's shared HTTP-client traffic through a configured proxy.

## Scope

The proxy can affect provider requests, model synchronization, web search, MCP over HTTP, update checks, and explicitly submitted rating/crash reports when those paths use the shared client. It does not transparently proxy:

- direct SSH connections
- local llama.cpp inference
- processes and networking inside the Alpine sandbox

The destination may still see traffic metadata, and the proxy operator can observe traffic according to the transport's encryption.

## Cleartext HTTP

Agora refuses to send API credentials over cleartext HTTP to a non-local host. Loopback, LAN, `.local`, and Tailscale endpoints are still allowed, so a self-hosted provider works without any extra setting; a public `http://` endpoint fails with an explanation instead.

**Settings → Network Proxy → Transport Security → Allow cleartext HTTP** is the opt-out from that guard and is off by default. Turn it on when you deliberately use a public `http://` endpoint you trust: requests, including their API keys, then travel unencrypted. Turn it off again as soon as the endpoint supports `https://`.

## Authentication and bypass

Configure the proxy type, host, port, optional username/password, and bypass rules accepted by the UI. Test the route before relying on it. A proxy password is included in an Agora export only if the secrets/API-key category is explicitly selected.

See [Privacy & Security](privacy.md).
