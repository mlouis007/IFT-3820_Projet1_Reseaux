## Routeur 

# CISCO 2921 : 3 PORTS 

```
putty >serial> clic droit > special commands> break>  (ctrl+B ou Alt+B)
teraterm> power on router  (…randomly rommon initialized…) > Contrôle >envoyer un break   ou  (ctrl+B ou Alt+B)
R1#rommon1 >
R1#confreg 0x2142
R1#reset
...router restart...
…assistant interactif :no

Effacer Tout  (factory reset)
R1#enable
R1#erase startup-config
R1#conf t
R1#config-register 0x2102
R1#exit
R1#copy running-config startup-config
R1#wr


```



## Commutateur 

# CISCO CATALYST 3750 : 48 PORTS 

```

Reset Switch  >poweroff/on switch > mode  > jusqu'à ce que le LED s’éteint 

switch :
#flash_init
#dir flash:
config.text  
vlan.dat
#delete flash:config.text
#delete flash:private-config.text
#delete flash:vlan.dat
#dir flash:      
#boot   




```

#
