n=0
for c in $CLICK; do n=$((n+1)); case $c in
 *\>*) a=${c%\>*}; b=${c#*\>}; x1=${a%,*}; y1=${a#*,}; x2=${b%,*}; y2=${b#*,}
   xdotool mousemove $x1 $y1; sleep .05; xdotool mousedown 1; sleep .4
   for i in 1 2 3 4 5 6 7 8; do xdotool mousemove $((x1+(x2-x1)*i/8)) $((y1+(y2-y1)*i/8)); sleep .1; done
   import -window root /tmp/mid$n.png; sleep .2; xdotool mouseup 1; xdotool mousemove 900 560; sleep 1;;
 hover*) c=${c#hover}; xdotool mousemove ${c/,/ }; sleep 1.5;;
 *) xdotool mousemove ${c/,/ }; sleep .5; xdotool mousedown 1; sleep .15; xdotool mouseup 1; sleep 1;;
esac; import -window root /tmp/st$n.png; done
