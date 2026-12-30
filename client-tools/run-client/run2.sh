cd /tmp/cl/system
wine L2.exe > /tmp/l2out.txt 2>&1 &
sleep ${1:-14}
import -window root /tmp/a1.png
bash /tmp/act.sh
[ -n "$END" ] && { xdotool mousemove 700 400 click 1; sleep 1; xdotool mousemove 700 420; for i in $(seq 40); do xdotool click 5; done; sleep .7; }
import -window root /tmp/a2.png
