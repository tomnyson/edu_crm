rootProject.name = "brisky-management-server"

// core dependencies
include("omnibox-boot-core-adapter")
include("omnibox-boot-core-interface")
include("omnibox-boot-core-security")

// project modules
include("brk-mgmt-bootstrap")
include("brk-mgmt-common")
include("brk-mgmt-persistence")
include("brk-mgmt-rest")
include("brk-mgmt-service")
