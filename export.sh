
#!/usr/bin/env bash

OUTPUT_DIR="exported"
mkdir -p "$OUTPUT_DIR"

# Collect eligible files
mapfile -d '' FILES < <(
    find . -type f \
        ! -path "./.git/*" \
        ! -path "./build/*" \
        ! -path "./.gradle/*" \
        ! -path "./exported/*" \
        ! -name "tree.txt" \
        ! -name "export.sh" \
        -print0 | sort -z
)

# Remove image files
FILTERED=()

for file in "${FILES[@]}"; do
    case "${file,,}" in
        *.png|*.jpg|*.jpeg|*.gif|*.bmp|*.webp|*.tif|*.tiff|*.ico|*.heic)
            continue
            ;;
    esac

    FILTERED+=("$file")
done

TOTAL=${#FILTERED[@]}
PARTS=10
PER_PART=$(( (TOTAL + PARTS - 1) / PARTS ))

for ((part=0; part<PARTS; part++)); do
    OUTPUT="$OUTPUT_DIR/part_$((part+1)).txt"
    START=$((part * PER_PART))
    END=$((START + PER_PART))

    {
        echo "PROJECT EXPORT - PART $((part+1))/$PARTS"
        echo "Total files: $TOTAL"
        echo "========================================"

        for ((i=START; i<END && i<TOTAL; i++)); do
            file="${FILTERED[$i]}"

            echo
            echo "========================================"
            echo "FILE: $file"
            echo "========================================"

            if file --mime "$file" | grep -q 'charset=binary'; then
                echo "[Binary file skipped]"
            else
                cat "$file"
            fi

            echo
        done
    } > "$OUTPUT"

    echo "Created: $OUTPUT"
done

echo
echo "Export complete: $TOTAL files across 10 TXT files."
