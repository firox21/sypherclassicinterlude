export WINEPREFIX=/tmp/wq2; unset TMPDIR TEMP TMP
pkill -f '[L]2.exe'; sleep 0.5
WINEDEBUG=${WD:--all} timeout ${T:-40} xvfb-run -a -s "-screen 0 1600x1000x24" bash /tmp/run2.sh $1
