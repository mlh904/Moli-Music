# optimized only: replicate Debug's effective R8 preservation settings.
# Keep inherited keep rules and SourceFile/LineNumberTable/debug attributes.
# R8 still merges DEX and consumes Baseline/Startup Profile inputs.
-dontshrink
-dontobfuscate
-dontoptimize
