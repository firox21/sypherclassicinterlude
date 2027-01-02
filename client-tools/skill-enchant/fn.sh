dr(){ xdotool mousemove $1 $2; sleep .3; xdotool mousedown 1; sleep .3; for i in $(seq 20); do xdotool mousemove_relative -- $3 $4; sleep .03; done; sleep .2; xdotool mouseup 1; sleep .5; }
c(){ xdotool mousemove $1 $2; sleep .3; xdotool mousedown 1; sleep .15; xdotool mouseup 1; sleep .7; }
s(){ import -window root /tmp/st$1.png; }
