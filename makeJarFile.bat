del jtwat.jar
copy baseline.jar jtwat.jar

jar -uvf jtwat.jar EDU\auburn\VGJ\*.class
jar -uvf jtwat.jar EDU\auburn\VGJ\gui\*.class
jar -uvf jtwat.jar EDU\auburn\VGJ\graph\*.class
jar -uvf jtwat.jar EDU\auburn\VGJ\util\*.class
jar -uvf jtwat.jar EDU\auburn\VGJ\algorithm\*.class
jar -uvf jtwat.jar EDU\auburn\VGJ\algorithm\tree\*.class
jar -uvf jtwat.jar EDU\auburn\VGJ\algorithm\shawn\*.class
jar -uvf jtwat.jar EDU\auburn\VGJ\algorithm\cgd\*.class
jar -uvf jtwat.jar EDU\auburn\VGJ\algorithm\cartegw\*.class
jar -uvf jtwat.jar EDU\auburn\VGJ\algorithm\examplealg\*.class

jar -uvf jtwat.jar de\mud\terminal\*.class
jar -uvf jtwat.jar de\mud\jta\plugin\*.class
jar -uvf jtwat.jar de\mud\jta\*.class

jar -uvf jtwat.jar TWHelp\*.class

jar -uvf jtwat.jar com\ibm\bsf\engines\rexx\*.class
jar -uvf jtwat.jar com\ibm\bsf\*.Properties

jar -uvf jtwat.jar jtwat.conf
jar -uvf jtwat.jar default.conf

jar -uvfm jtwat.jar META-INF\manifest.mf

java -jar JOpt.jar jtwat.jar
del install\jtwat.jar
move jtwat_o.jar install\jtwat.jar

del nonjar.jar
jar -cvfM nonjar.jar license.txt
jar -uvf nonjar.jar jtwat.conf
jar -uvf nonjar.jar proxy.properties
jar -uvf nonjar.jar *.class
jar -uvf nonjar.jar bin\BSF4Rexx.dll
jar -uvf nonjar.jar bin\regina.dll


copy nonjar.jar install

copy *.class install
copy jtwat.conf install
copy proxy.properties install
