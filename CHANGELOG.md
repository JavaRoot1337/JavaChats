JavaChats 2.0.2 - Folia & Shutdown Hardening (Paper & Folia)

[+] Replaced world.getPlayers() iteration in local chat delivery with thread-safe online player dispatch per EntityScheduler.
[+] Added HttpClient shutdownNow() cleanup in GhUpd and AiClient on plugin disable.
[+] Optimized mention scanning in ChatPing to a single pass and skipped regex highlighting for unmentioned recipients.
[+] Added player error feedback when AI moderation fails under block failure policy.
[/] Removed /msg usage notice on empty normal chat input and standardized dashes across Russian messages and docs.
[+] ver - 1.21 - 26.3 (Paper / Folia, Java 21+)
