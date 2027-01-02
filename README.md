<!--
SPDX-FileCopyrightText: Saalim Quadri <danascape@gmail.com>
SPDX-License-Identifier: Apache-2.0
-->

# Clock

Clock is an open source alarm clock for Android, with timers, a stopwatch, world clocks and a
bedtime routine. It has no ads, no tracking and no internet permission.

<a href="https://play.google.com/store/apps/details?id=org.prauga.clock"><img src="https://play.google.com/intl/en_us/badges/images/generic/en_badge_web_generic.png" alt="Get it on Google Play" height="80"></a>
<a href="https://github.com/PVOT-OSS/Clock/releases"><img src="https://user-images.githubusercontent.com/69304392/148696068-0cfea65d-b18f-4685-82b5-329a330b1c0d.png" alt="Get it on GitHub" height="80"></a>
<a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/PVOT-OSS/Clock"><img src="https://raw.githubusercontent.com/ImranR98/Obtainium/b1c8ac6f2ab08497189721a788a5763e28ff64cd/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="80"></a>

<p>
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" alt="Alarms" width="230">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" alt="Timers" width="230">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/5.png" alt="Bedtime" width="230">
</p>

## Features

- Alarms that repeat on chosen days, ring once on a date, or pause for a holiday
- Labels, colours, your own sounds (a file or a recording) and vibration
- Named alarm groups you can collapse, and switch on or off together
- Slide up to dismiss and down to snooze, or tap; volume buttons, flip or shake work too
- Gradually increasing volume and a sunrise that brightens the screen before the alarm
- Dismiss an upcoming or snoozed alarm early, or turn off all alarms at once
- Warnings when battery or permission settings could keep alarms from ringing, and the reason an
  alarm was missed
- Several timers at once, with saved timers you name and one-tap extra minutes
- Stopwatch ring with laps, fastest and slowest highlighted, saved times and sharing
- World clocks for 340 cities or places of your own, sorted by name or time zone, with a home clock
  while you travel
- Bedtime dial with a sleep goal, reminder, wake-up alarm, Do Not Disturb at night, white, pink
  and brown noise, and tomorrow's first calendar event
- Screen saver with a night mode
- Widgets: analog clock with three faces, digital, stacked, stopwatch and timer
- Quick Settings tiles and live notifications for the timer and stopwatch
- Two panes on tablets, foldables and phones on their side
- Light and dark themes

Requires Android 12 or newer.

## Privacy

Clock has no internet permission. Your alarms and settings stay on your phone. See the [privacy
policy](PrivacyPolicy.md).

## Build

```sh
git clone https://github.com/PVOT-OSS/Clock
cd Clock
./gradlew assembleDebug
```

You need JDK 21 and the Android SDK.

## Chat

You can chat with the community on [Discord](https://discord.gg/mkYWaJhV6U).

## Reporting bugs

Open an [issue](https://github.com/PVOT-OSS/Clock/issues) with:

- Steps to reproduce it
- What you did, and what happened
- Clock version
- Device / OS information

Leave out anything private.

## Contributing

Contributions welcome! Please see the [contributing guide](https://pvot-oss.github.io/contribute/guide/), and
sign off your commits (`git commit -s`). Before you open a pull request, run:

```sh
./gradlew spotlessCheck detekt dependencyGuard :quality:konsist:test testDebugUnitTest lintDebug
```

## Credits

- Forked from LineageOS's [DeskClock](https://github.com/LineageOS/android_packages_apps_DeskClock),
  the Android Open Source Project clock
- [Tabler Icons](https://tabler.io/icons)

## Contact

Clock is developed and maintained by [Saalim Quadri](https://github.com/danascape).

## License

Copyright (c) The Android Open Source Project, The LineageOS Project and Saalim Quadri

Apache-2.0, see [LICENSES](LICENSES/Apache-2.0.txt). Tabler Icons are under the
[MIT License](LICENSES/MIT.txt).

Google Play and the Google Play logo are trademarks of Google LLC.
