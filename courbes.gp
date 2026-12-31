# Trace les 4 courbes de l'étude (gnuplot courbes.gp)
# resultats.txt : index 0 = désordre, index 1 = ordre
# les temps de resultats.txt sont en secondes : on les multiplie par 1000 pour les avoir en millisecondes
# colonnes : 1 = n, 2 = ABR construction, 3 = ABR recherche, 4 = ARN construction, 5 = ARN recherche

set terminal pngcairo size 640,480 font "DejaVu Sans,11"
set logscale xy
set format x "%g"
set format y "%g"
set xlabel "n"
set ylabel "temps (ms)"
set key left top
set grid
set xrange [1000:1000000]

set output "ordre_construction.png"
set title "Construction - clés dans l'ordre"
plot "resultats.txt" index 1 using 1:($2*1000) with linespoints lw 2 pt 7 lc rgb "red"  title "ABR", \
     ""              index 1 using 1:($4*1000) with linespoints lw 2 pt 7 lc rgb "blue" title "ARN"

set output "ordre_recherche.png"
set title "Recherche - clés dans l'ordre"
plot "resultats.txt" index 1 using 1:($3*1000) with linespoints lw 2 pt 7 lc rgb "red"  title "ABR", \
     ""              index 1 using 1:($5*1000) with linespoints lw 2 pt 7 lc rgb "blue" title "ARN"

set output "desordre_construction.png"
set title "Construction - clés dans le désordre"
plot "resultats.txt" index 0 using 1:($2*1000) with linespoints lw 2 pt 7 lc rgb "red"  title "ABR", \
     ""              index 0 using 1:($4*1000) with linespoints lw 2 pt 7 lc rgb "blue" title "ARN"

set output "desordre_recherche.png"
set title "Recherche - clés dans le désordre"
plot "resultats.txt" index 0 using 1:($3*1000) with linespoints lw 2 pt 7 lc rgb "red"  title "ABR", \
     ""              index 0 using 1:($5*1000) with linespoints lw 2 pt 7 lc rgb "blue" title "ARN"
