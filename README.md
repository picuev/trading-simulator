# Virtual Trading Simulator

Simulador de escritorio de compra y venta de acciones con dinero ficticio, desarrollado como
**trabajo final del curso de Patrones de Diseño**.

Cada usuario empieza con **$10,000 virtuales** y puede comprar y vender acciones de 20 empresas
inventadas. Los precios cambian automáticamente cada 5 segundos, por lo que el usuario puede
ganar o perder dinero según sus decisiones.

## Funcionalidades

- **Login y registro** de usuarios, con contraseñas protegidas mediante hash SHA-256.
- **Mercado:** 20 acciones en 4 sectores (Tecnología, Minería, Finanzas, Farmacéutica), con precios en vivo.
- **Comprar y vender** acciones al precio actual, con validación de saldo y de acciones disponibles.
- **Portafolio:** acciones que posee el usuario, su valor actual y su ganancia o pérdida.
- **Historial** de todas las operaciones realizadas.
- **Planes de comisión:** Básico (1% del monto) o Premium ($2.00 fijos por operación), más IGV del 18% sobre la comisión.

## Tecnologías

| Tecnología | Uso |
| --- | --- |
| Java [JDK 24 min.] | Lenguaje principal |
| Java Swing | Interfaz gráfica |
| Apache Ant + NetBeans | Proyecto y compilación |
| MySQL (XAMPP) | Base de datos |
| JDBC (MySQL Connector/J) | Conexión a la base de datos (incluido en `lib/`) |
| Git + GitHub | Control de versiones |

## Patrones de diseño

| Tipo | Patrón | Dónde se usa |
| --- | --- | --- |
| Creacional | **Singleton** | `DatabaseConnection`: una sola conexión a la base de datos |
| Creacional | **Factory Method** | `OrderFactory`: crea órdenes de compra o de venta |
| Estructural | **Facade** | `TradingFacade`: único punto de acceso de las pantallas al sistema |
| Estructural | **Decorator** | `CommissionDecorator` y `TaxDecorator`: suman comisión e IGV al costo de una operación |
| Comportamiento | **Observer** | `MarketSimulator`: avisa a las pantallas cuando cambian los precios |
| Comportamiento | **Strategy** | `BasicCommission` y `PremiumCommission`: forma de calcular la comisión según el plan |

## Estructura del proyecto

```
trading-simulator/
├── database/database.sql      Script de la base de datos (tablas + datos de prueba)
├── lib/                       Driver MySQL Connector/J
└── src/trading/
    ├── model/                 User, Stock, Holding, Transaction
    ├── dao/                   DatabaseConnection (Singleton), UserDAO, TradingDAO
    ├── service/               TradingFacade (Facade) y su implementación
    ├── market/                MarketSimulator y PriceObserver (Observer)
    ├── patterns/              Factory Method, Decorator y Strategy
    ├── ui/                    MainFrame y las pantallas
    ├── util/                  Session, PasswordUtil
    └── exception/             Excepciones del negocio
```

## Requisitos

- [JDK 24] o superior
- NetBeans (con soporte para proyectos Ant)
- XAMPP (MySQL)

## Instalación y ejecución

1. **Clonar el repositorio:**
   ```bash
   git clone [URL DEL REPOSITORIO]
   ```
2. **Iniciar MySQL** desde el panel de control de XAMPP.
3. **Crear la base de datos:** abrir `http://localhost/phpmyadmin` → pestaña **Importar** →
   seleccionar `database/database.sql` → **Importar**.
   > ⚠️ El script borra y vuelve a crear la base `trading_simulator`. Todos los datos de prueba se reinician.
4. **Abrir el proyecto** en NetBeans: **File → Open Project** → carpeta `trading-simulator`.
5. **Ejecutar** con **Run**.

La aplicación se conecta a `localhost:3306` con el usuario `root` **sin contraseña**
(configuración por defecto de XAMPP). Si tu MySQL usa otra contraseña, cámbiala en
`src/trading/dao/DatabaseConnection.java` solo en tu copia local, sin subirla al repositorio.

## Usuarios de prueba

| Usuario | Contraseña | Plan |
| --- | --- | --- |
| `demo_basic` | `demo123` | Básico (1% de comisión) |
| `demo_premium` | `demo123` | Premium ($2.00 fijos) |

Ambos usuarios ya tienen acciones compradas, para probar el portafolio y el historial.

## Cálculo del costo de una operación

```
monto     = precio × cantidad
comisión  = Básico: monto × 1%   |   Premium: $2.00
IGV       = comisión × 18%
Compra: total = monto + comisión + IGV
Venta:  total = monto − comisión − IGV
```

Ejemplo (plan Básico): comprar 10 acciones a $32.40 → monto $324.00 + comisión $3.24 + IGV $0.58 = **$327.82**.

## Integrantes
- · Chávez Espinoza, Mein Paul (U24207650)
- · Becerra Aranda, Fernando Fidel (U24251721)
- · Cusimayta Evanan, Piero Fernando (U24301038)
- · Camacho Chavez, Gean Marco Aldhair (U24270479)
- · Fuentes Yacila, Abraham Joel (U23325248)

**Curso:** Patrones de Diseño · **Docente:** Roosevelt Vladimir Lopez Uribe · **Grupo:** 3 · **Fecha:** 06/12/2026
