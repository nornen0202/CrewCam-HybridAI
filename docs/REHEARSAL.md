# Rehearse on one phone

Open **Try the rehearsal** from the first screen, or from **Settings**. It needs neither camera nor Nearby permission. The bundled five-second race scene was generated with Google Flow. You can also open your own MP4 that is at least 1.5 seconds long.

1. The rehearsal starts with two virtual cameras, A and B, showing the same full frame. Keep "the runner in the teal top" or name another subject. You can also choose a subject in the opening still.
2. Choose where to analyze the frames. **On this phone** is the default and requires a local model. To use a phone without one, tap **Analysis: On this phone** and choose **Allow cloud fallback**. The phone tries its local model first. Google may process the reduced frames, the subject name and the matched point if you selected a subject in the still. The choice cannot change during a run. Opening another clip sets it back to **On this phone**.
3. Tap **Check starting views**. Each view makes its own Firebase AI Logic request, and the crew's rules assign a framing to each view. Each result shows where its check ran.
4. Choose **Apply suggested framing** or **Keep current views**, then tap **Check new frames**. A later frame decides the result. Applying a suggestion does not pass on its own.
5. Tap **Play both virtual views** to play both crops on the same clock. Tap **Reset for another take** to try again.

The bundled race scene is checked at the frames nearest 0.25 and 0.75 seconds. Other clips use 0.50 and 1.50 seconds. When a subject's box is at least as tall as it is wide, a suggested close view normally keeps space above it and cuts off its lower part. If you selected a detail that could leave that crop, CrewCam uses a centered crop instead.

**Run details** shows the source time, crop, response source, model and response time for each check. The app saves each run as JSON in its external `files/rehearsals` folder. The record includes the selected route and the source clip's SHA-256. [Results with 1.0.1](validation/README.md)

**First Finish framing study** is a separate example. Its two views were framed by hand and do not use AI.
