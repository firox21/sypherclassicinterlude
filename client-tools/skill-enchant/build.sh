cd /home/user/sypherclassicinterlude; git checkout -q dist/game/data/stats; python3 /tmp/w/tools/conv.py | grep holes
CP=$(ls $PWD/dist/libs/*.jar | grep -v sources | grep -v Dashboard | tr '\n' ':'); rm -rf /tmp/w/bin /tmp/w/sbin; mkdir /tmp/w/bin
(cd java; javac -g -nowarn -encoding UTF-8 -cp $CP -d /tmp/w/bin $(find . -name '*.java') 2>&1 | grep -A3 error)
(cd dist/game/data/scripts; javac -nowarn -encoding UTF-8 -cp /tmp/w/bin:$CP -d /tmp/w/sbin $(find handlers -name '*.java') 2>&1 | grep -A3 error)
cd dist/game; timeout 300 java -cp /tmp/w/bin:/tmp/w/sbin:$CP:/tmp/w/h T > /tmp/w/load.log 2>&1; grep 'WARNING\|SEVERE' /tmp/w/load.log | grep -v 'No skill info' | sed 's/[0-9]\+/N/g' | sort | uniq -c | head; awk '{print $4}' /tmp/w/loaded.txt | sort | uniq -c
