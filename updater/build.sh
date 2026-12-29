#!/bin/sh
# Builds the two programs with Mono's compiler. They run on the .NET Framework that Windows 10 and 11 include.
set -e
cd "$(dirname "$0")"
mkdir -p out
mcs -nologo -sdk:4.5 -target:winexe -out:out/L2SypherUpdater.exe -win32icon:assets/favicon.ico \
  -resource:assets/logo.png,logo.png -resource:assets/favicon.ico,app.ico \
  -r:System.Drawing.dll -r:System.Windows.Forms.dll src/Common.cs src/Engine.cs src/Updater.cs
mcs -nologo -sdk:4.5 -out:out/L2SypherPublish.exe src/Common.cs src/Publisher.cs
cp kit/* out/
