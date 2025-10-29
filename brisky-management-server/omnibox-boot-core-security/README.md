# Security Components

The components are providing support to specific security related aspects.

## Features:

* Consuming incoming custom security headers and storing them in the Security Context
* Providing easier access to the values stored in the Security Context through `SecurityContextHelper`
* Defining the necessary classes (e.g. `RestSecurityInterceptor`) to propagate the custom security headers to
  downstream services

Services which are integrating this component should only use the data provided by `SecurityContextHelper`. 