#!/usr/bin/perl -w
 
use Fcntl ':flock'; # import LOCK_* constants
use CGI qw/param start_html end_html header/;
 
$name = param('name');
 
print header;
open(FILE,"pub/$name");
#read FILE,data, 1000000;
 
print <FILE>;
