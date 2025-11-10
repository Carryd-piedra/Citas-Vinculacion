# servicio_citas_udipsai

## Rutas:
- ### Probar
    - api/hello
- ### SpringDoc
    - /v3/api-docs
- ### Actuator
    - /actuator
- ### Pacientes
    - **GET:**
        - api/pacientes
        - api/pacientes/{id}
        - api/pacientes/filtro?id={}&cedula={}&nombresApellidos={}
- ### Citas
    - **GET:**
        - api/citas
        - api/citas/{id}
        - api/citas/pendientes
        - api/citas/canceladas
        - api/citas/terminadas
        - api/citas/filtro?idCita={}&fichaPaciente={}&fecha={dd-MM-yyyy}
        - api/citas/horas-libres/{profesionalId}/{dd-MM-yyyy}
    - **POST:**
        - api/citas
    - **PUT:**
        - api/citas/reagendar/{id}
    - **PATCH:**
        - api/citas/cancelar/{id}
        - api/citas/finalizar/{id}
