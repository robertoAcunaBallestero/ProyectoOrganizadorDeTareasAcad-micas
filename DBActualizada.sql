
USE OrganizadorTareasDB;
GO

IF COL_LENGTH('dbo.Tareas', 'HorasEstimadas') IS NULL
    ALTER TABLE dbo.Tareas ADD HorasEstimadas FLOAT NOT NULL
        CONSTRAINT DF_Tareas_HorasEstimadas DEFAULT 2;

IF COL_LENGTH('dbo.Tareas', 'PesoPorcentaje') IS NULL
    ALTER TABLE dbo.Tareas ADD PesoPorcentaje FLOAT NOT NULL
        CONSTRAINT DF_Tareas_PesoPorcentaje DEFAULT 0;

IF COL_LENGTH('dbo.Tareas', 'NotaObtenida') IS NULL
    ALTER TABLE dbo.Tareas ADD NotaObtenida FLOAT NULL;
GO