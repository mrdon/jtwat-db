nmake /f win_bsf4rexx.mak clean_dll
nmake /f win_bsf4rexx.mak regina
nmake /f win_bsf4rexx.mak clean
move BSF4REXX.dll ..
del BSF4REXX_REGINA.dll
