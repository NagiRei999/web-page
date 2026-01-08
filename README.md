ChatLinkEvents (Paper)

- /chatlink <url> : link your live URL
- /chatlink off   : stop listening
- /chatlink status

Config-driven events:
- triggers -> commands
- %owner% is replaced with the MCID of the player who linked the URL
- Commands are executed as CONSOLE (OP equivalent)

NOTE:
This scaffold is BUILDABLE out-of-the-box.
Live comment integrations (TikTok/Twitch/YouTube) are stubbed.
Replace CommentSource implementations to connect real platforms.