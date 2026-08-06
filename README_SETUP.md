# Iron Log — Capacitor + GitHub Actions setup

## Important change from before
Your previous APK (via PWABuilder) was a **TWA** — a thin shell pointing at your
live Netlify website. Updating the app just meant redeploying the website.

This new setup uses **Capacitor**, which **bundles your `www` folder directly
into the APK** at build time. That means:
- You get real native code access (needed for things like a notification-bar timer)
- BUT: updating the app now means rebuilding the APK (push to GitHub → download
  new APK), not just redeploying a website
- This APK will NOT need `assetlinks.json` or any Netlify site at all — it's
  fully self-contained

## Step 1 — Upload these files to your repo (drag and drop is fine)
Upload everything in this zip **except `build.yml`** using GitHub's normal
drag-and-drop upload page (the one you were just on):
- `www/` (the whole folder)
- `package.json`
- `capacitor.config.json`

## Step 2 — Create the workflow file separately (important!)
Folders starting with a dot (like `.github`) can get silently skipped by
drag-and-drop uploads — this bit us before with Netlify. Avoid that entirely:

1. On your repo's main page, click **Add file → Create new file**
2. In the filename box, type the FULL path (GitHub will create the folders
   automatically):
   ```
   .github/workflows/build.yml
   ```
3. Open `build.yml` from this zip, copy its entire contents
4. Paste into GitHub's editor box
5. Scroll down, click **Commit changes**

## Step 3 — Watch it build
1. Go to the **Actions** tab on your repo
2. You should see a build running (triggered automatically by your commit)
3. Wait a few minutes — first build is slower (~5-10 min)
4. If it succeeds (green checkmark), click into the run → scroll to
   **Artifacts** → download `iron-log-debug-apk`
5. Unzip that download to get `app-debug.apk` — install it on your phone like
   the others

## If the build fails (red X)
Click into the failed run, open the step that failed (shown in red), and
paste me the error text — I'll help debug it. This is normal for a first
attempt at a new pipeline; don't worry if it takes a round or two to get
working.

## What's next
Once this base build works, the next step is adding the actual native plugin
code for a live notification-bar session timer — that's a separate follow-up
once we confirm this pipeline builds successfully.
