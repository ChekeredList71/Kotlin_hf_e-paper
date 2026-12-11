# This doc tracks installed packages and system changes on OS level

# installed packages
```
sudo apt install openjdk-25-jdk-headless mpv wireguard openresolv   wireplumber
```

- install java 25 (headless)
- enabled SPI, I2C
- -add user to audio group `sudo usermod -aG audio pi`
- installed `wpctl`: `sudo apt install wireplumber`
- enable wg0 on boot with systemd: `sudo systemctl enable wg-quick@wg0.service`, `sudo systemctl start wg-quick@wg0.service`
- set subsonic env vars in `~/.ssh/environment`
- enable `PermitUserEnvironment yes` in `/etc/ssh/sshd_config`
- install `wireguard openresolv`
- set up wireguard peer to access Navidrome
- install `mpv`