#!/usr/bin/env bash
set -euo pipefail

CSV_FILE="target/site/jacoco/jacoco.csv"

echo "📊 Code Coverage Report"
echo "========================"

if [ ! -f "$CSV_FILE" ]; then
    echo "❌ Coverage report not found at $CSV_FILE. Run 'mvn clean test' first." >&2
    exit 1
fi

echo "📈 Coverage Summary:"
echo "-------------------"

awk -F',' '
function pct(covered, total) {
    if (total == 0) return "N/A"
    return sprintf("%.1f%%", (covered * 100.0) / total)
}
NR > 1 && $2 == "notes_app" {
    cls = $3
    inst_m = $4 + 0; inst_c = $5 + 0; inst_t = inst_m + inst_c
    br_m   = $6 + 0; br_c   = $7 + 0; br_t   = br_m + br_c
    ln_m   = $8 + 0; ln_c   = $9 + 0; ln_t   = ln_m + ln_c
    mth_m  = $12 + 0; mth_c = $13 + 0; mth_t = mth_m + mth_c

    printf "📝 %s:\n", cls
    printf "   Instructions: %s (%d/%d)\n", pct(inst_c, inst_t), inst_c, inst_t
    printf "   Branches:     %s (%d/%d)\n", pct(br_c, br_t), br_c, br_t
    printf "   Lines:        %s (%d/%d)\n", pct(ln_c, ln_t), ln_c, ln_t
    printf "   Methods:      %s (%d/%d)\n\n", pct(mth_c, mth_t), mth_c, mth_t

    tot_inst_c += inst_c; tot_inst_t += inst_t
    tot_br_c   += br_c;   tot_br_t   += br_t
    tot_ln_c   += ln_c;   tot_ln_t   += ln_t
    tot_mth_c  += mth_c;  tot_mth_t  += mth_t
    tot_cls++
    if (inst_c > 0) cov_cls++
}
END {
    print "🎯 Overall Coverage:"
    print "-------------------"
    printf "Instructions: %s (%d/%d)\n", pct(tot_inst_c, tot_inst_t), tot_inst_c, tot_inst_t
    printf "Branches:     %s (%d/%d)\n", pct(tot_br_c, tot_br_t), tot_br_c, tot_br_t
    printf "Lines:        %s (%d/%d)\n", pct(tot_ln_c, tot_ln_t), tot_ln_c, tot_ln_t
    printf "Methods:      %s (%d/%d)\n", pct(tot_mth_c, tot_mth_t), tot_mth_c, tot_mth_t
    printf "Classes:      %s (%d/%d)\n", pct(cov_cls, tot_cls), cov_cls, tot_cls
}
' "$CSV_FILE"

echo ""
echo "📖 For detailed HTML report, open: target/site/jacoco/index.html"
