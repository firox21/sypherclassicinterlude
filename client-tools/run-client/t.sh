# t.sh name : run with u/xdat given, report whether crash
cp $2 /tmp/cl/system/Interface.u; cp $3 /tmp/cl/system/Interface.xdat
T=${T:-60} bash /tmp/go.sh ${4:-22} >/dev/null 2>&1; cp /tmp/a2.png /tmp/r_$1.png
echo "$1 crashwhite=$(convert /tmp/a2.png -crop 200x60+600+510 -format '%[fx:mean]' info:)"
