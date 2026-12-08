#!/usr/bin/env bash


#Look at @see start.sh on how to run it. 

set -euo pipefail
shopt -s nullglob # empty folder called Music loads


# cd "$(dirname "${BASH_SOURCE[0]}")/.."


if ! command -v yt-dlp &> /dev/null; then
  echo "Please install yt-dlp"
  exit 1
fi 


mkdir -p ~/Music 
cd ~/Music

echo "Pick a folder"
select folder in */ "New folder"; do 
  [[ -n "$folder" ]] && break 
done 

if [[ "$folder" == "New folder" ]]; then 
  read -rp "Folder name: " folder
  mkdir -p "$folder"
fi 

read -rp "URL: " url 

yt-dlp -x --audio-format mp3 -o "$folder/%(title)s.%(ext)s" "$url"
