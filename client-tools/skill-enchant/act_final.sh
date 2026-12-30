cr(){ import -window root -crop 200x60+600+510 /tmp/z.png; [ "$(convert /tmp/z.png -format '%[fx:mean>0.8?1:0]' info:)" = 1 ]; }
c(){ cr && return; xdotool mousemove $1 $2; sleep .3; xdotool mousedown 1; sleep .15; xdotool mouseup 1; sleep .7; }
s(){ import -window root /tmp/st$1.png; }
xdotool mousemove 444 205; xdotool mousedown 1; sleep .3; for i in 1 2 3 4 5 6; do xdotool mousemove $((444+i*140)) 205; sleep .1; done; xdotool mouseup 1; sleep .4
c 400 253; c 307 310; s 1
c 700 443; s 2
c 832 589; s 3
cr || { xdotool key BackSpace; xdotool key BackSpace; xdotool type 3; sleep .3; }; xdotool mousemove 852 702; sleep .3; xdotool mousedown 1; sleep .1; xdotool mouseup 1; s 4
if cr; then xdotool mousemove 700 420 click 1; for i in $(seq 40); do xdotool click 5; done; sleep .7; s 5
else T0=$(date +%s%N); for i in $(seq 5 32); do s $i; echo "$i $((($(date +%s%N)-T0)/1000000))" >> /tmp/times.txt; sleep .1; done
xdotool mousemove 420 222; xdotool mousedown 1; sleep .3; for i in 1 2 3 4 5; do xdotool mousemove $((420+i*50)) $((222+i*12)); sleep .1; done; xdotool mouseup 1; sleep .6; s 40; fi

if cr; then xdotool mousemove 700 420 click 1; for i in $(seq 4); do xdotool click 5; done; sleep .7; import -window root /tmp/hist.png; xdotool click 5; xdotool click 5; sleep .5; import -window root /tmp/hist2.png; fi
