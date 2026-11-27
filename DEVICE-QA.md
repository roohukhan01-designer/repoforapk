# Device QA checklist

Run these checks after installing the debug APK on a physical Android phone.

## Navigation and setup
- [ ] Home opens with no clipped controls.
- [ ] Local, Host, Join and Settings each open their own section.
- [ ] Bottom navigation remains reachable on small screens.
- [ ] Add/remove players and rename seats.
- [ ] Switch an open seat between Player and Bot.
- [ ] Start a 2-player and a 4-player match.

## Gameplay
- [ ] Dice rolls only for the active human or bot.
- [ ] A six releases a token from the yard.
- [ ] Token movement follows the board path.
- [ ] Safe squares prevent captures.
- [ ] Captures return opponent tokens to the yard.
- [ ] Sixes/captures grant bonus turns; three consecutive sixes lose the turn.
- [ ] Tokens reach home and final placements are correct.
- [ ] Back button asks before leaving an active match.
- [ ] Save, exit and resume a local match.

## Local-network multiplayer
- [ ] Host on a Wi-Fi network.
- [ ] Host on a phone hotspot.
- [ ] Guest joins using the host IP address.
- [ ] Host sees the guest in the correct seat.
- [ ] Host starts the match and guest sees the same board state.
- [ ] Guest can roll and select only their own tokens.
- [ ] Guest disconnect triggers bot takeover.
- [ ] Stop hosting and leave room cleanly.

## Accessibility and device checks
- [ ] Test 360px-wide and 412px-wide Android screens.
- [ ] Test Android system back and app resume.
- [ ] Test sound on/off and vibration.
- [ ] Confirm no accidental horizontal scrolling.
- [ ] Confirm board and dice are large enough for touch input.
