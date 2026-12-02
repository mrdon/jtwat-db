#!/usr/bin/perl -w
 
use Fcntl ':flock'; # import LOCK_* constants
use CGI qw/param start_html end_html header/;
 
 
print header;
   $name = param('name');
   $busts = param('data');
 
   open(F, ">pub/$name");
   flock(F,LOCK_EX);
   print F $busts;
   flock(F,LOCK_UN);
   close F;
   chmod 0666, "pub/$name"
