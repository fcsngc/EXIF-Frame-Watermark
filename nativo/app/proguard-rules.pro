# Regras do R8 pra variante "optimized" (medição de FPS, ver
# build.gradle.kts). Propositalmente mínimas:
#
# - Compose, Material3, Play Billing, Haze e AndroidX trazem as
#   próprias consumer rules nos AARs — nada a repetir aqui.
# - O app não usa reflexão (sem Class.forName/getDeclared*), nem
#   serialização por nome de classe: dados persistem em
#   SharedPreferences/JSON manual com chaves fixas, então o R8 pode
#   renomear/remover livremente.
# - Logos/amostras/HaldCLUT são assets abertos por nome de arquivo
#   (assets/logos/<id>.svg etc.); assets não passam pelo shrink de
#   recursos, então não precisam de keep.
# - Entry points do manifest (MainActivity, FileProvider) são
#   mantidos automaticamente pelo R8.
#
# Se um crash só aparecer na variante otimizada, adicionar aqui a
# regra pontual da classe envolvida — nunca keep amplo do pacote.
