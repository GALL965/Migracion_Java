--++++++++++  ALTA DE ARTICULOS   +++++++++++++++++

INSERT INTO articulo(clave, nombre, marca, fechasalida, tipo, precio, existencia, requisitosHW, requisitosSW, descripcion, imagen, bajaLogica)
VALUES (
	'SW00001',
	'Office 2010',
	'Microsoft',
	'2015-03-15',
	'Ofim�tica',
	3000,
	4,
	'Procesador: 500 MHz
RAM: 256 MB
Disco duro: 3 GB
Monitor: 1024 x 576',
	'Sistema operativo: Windows XP SP3 (32 bits) en adelante
Adicionales: Internet Explorer 6',
	'Microsoft Office 2010 (nombre c�digo Office 14) es una versi�n de la suite ofim�tica Microsoft Office de Microsoft y sucesora de Microsoft Office 2007. Office 2010 incluye compatibilidad extendida para diversos formatos de archivos, actualizaciones de la interfaz de usuario, y una experiencia de usuario refinada. Es compatible con Windows XP SP3 (32-bit), Windows Vista SP1 y Windows 7. Por primera vez y con la introducci�n de Office 2010, la suite est� disponible en una compilaci�n para arquitecturas de 64 bits, aunque s�lo para los sistemas operativos de n�cleo NT 6.x, como Windows Vista, Windows 7 y Windows Server 2008/2008 R2. Los sistemas operativos de 64 bits anteriores de n�cleo NT 5.x como Windows XP Professional x64 Edition y Windows Server 2003/2003 R2 no est�n soportados oficialmente.
    ',
    'SW00001',
	0
);

INSERT INTO articulo(clave, nombre, marca, fechasalida, tipo, precio, existencia, requisitosHW, requisitosSW, descripcion, imagen, bajaLogica)
VALUES (
	'SW00002',
	'Windows 7 Ultimate 32 & 64 bits',
	'Microsoft',
	'2008-03-15 ',
	'Operativo',
	5000,
	13,
	'Procesador: 1 GHz
RAM: 1 GB para 32 bits y 2 GB para 64 bits
Tarjeta gr�fica: Dx9 con soporte de controladores WDDM 1.0
Disco duro: 16 GB para 32 bits y 20 GB para 64 bits
Lector: DVD-R',
	'N/D',
	'A�ade sobre la edici�n Professional de Windows 7, caracter�sticas de seguridad y protecci�n de datos como BitLocker en discos duros externos e internos, Applocker, Direct Access, BranchCache, soporte a im�genes virtualizadas de discos duros (en formato VHD) y el paquete de opci�n multilenguaje. �nicamente se vende por volumen bajo contrato empresarial Microsoft software Assurance. Tambi�n es la �nica que da derecho a la suscripci�n del paquete de optimizaci�n de escritorio MDOP.',
    'SW00002',
	0
);

INSERT INTO articulo(clave, nombre, marca, fechasalida, tipo, precio, existencia, requisitosHW, requisitosSW, descripcion, imagen, bajaLogica)
VALUES (
	'SW00003',
	'AutoCAD',
	'AutoDesk',
	'1012-03-24',
	'Desarrollo',
	7251,
	0,
	'Procesador: Intel Pentium 4
Procesador: AMD Athlon Dual Core 3.0 GHz
RAM: 4 GB
Monitor: 1024 x 768 con color verdadero
Disco duro: 2 GB',
	'Sistema operativo: Windows XP (SP3) en adelante
Navegador: Internet Explorer 7.0
.NET Framework 4.0',
	'Autodesk AutoCAD es un programa de dise�o asistido por computadora para dibujo en dos y tres dimensiones. Actualmente es desarrollado y comercializado por la empresa Autodesk. El t�rmino AutoCAD surge como creaci�n de la compa��a Autodesk, teniendo su primera aparici�n en 1982. AutoCAD es un software reconocido a nivel internacional por sus amplias capacidades de edici�n, que hacen posible el dibujo digital de planos de edificios o la recreaci�n de im�genes en 3D. ',
    'SW00003',
	0
);

INSERT INTO articulo(clave, nombre, marca, fechasalida, tipo, precio, existencia, requisitosHW, requisitosSW, descripcion, imagen, bajaLogica)
VALUES (
	'SW00004',
	'Rosetta Stone',
	'Rosetta Stone Ltd',
	'2010-07-21',
	'Educativo',
	1500,
	10,
	'Procesador: 500 Mhz
RAM: 128 MB
Disco duro: 125 MB
Resoluci�n de pantalla: 800 x 600',
	'Sistema operativo: Windows 2000 en adelante
Sistema operativo: Mac OS 10.3.9 en adelante',
	'Rosetta Stone es un programa para aprender idiomas que es producido por Rosetta Stone, Inc.. El t�tulo de este programa es una referencia a la Piedra Rosetta, una piedra con inscripciones que ayud� a los investigadores a descifrar la escritura del Egipcio Antiguo. ',
    'SW00004',
	0
);


--++++++++++  ALTA DE USUARIOS  +++++++++++++++++

INSERT INTO usuario(clave, psswd, tipo) VALUES ('admin', '123456', 0);
INSERT INTO usuario(clave, psswd, tipo) VALUES ('opp026', '123456', 1);

--++++++++++  ALTA DE CLIENTES  +++++++++++++++++

INSERT INTO cliente(clave, nombreUsuario, apellidoP, apellidoM, telefonoF, telefonoC, correoE) VALUES ('opp026', 'Oscar', 'p', 'Prieto', '72-8-88-14', '72-5-33-66', 'opp@hotmail.com');

--++++++++++  VENTA DE ARTICULOS   +++++++++++++++++

--INSERT INTO venta(articuloclave, fecha, apartado, claveVenta) VALUES (?, ?, ?, ?);


--++++++++++  ALTA DIRECCION   +++++++++++++++++

--INSERT INTO direccion(calle, numExt, numInt, colonia, ciudad, estado, codigopostal, ventaarticuloclave) VALUES (?, ?, ?, ?, ?, ?, ?, ?);