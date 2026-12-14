package ro.caresync.dto;

import ro.caresync.domain.*;

public final class DTOMapper {

    private DTOMapper() {
    }

    // Mapare Cabinet
    public static CabinetDTO toDTO(Cabinet cabinet) {
        return new CabinetDTO(
                cabinet.getIdCabinet(),
                cabinet.getDenumire(),
                cabinet.getLocatie()
        );
    }

    // Mapare ServiciuMedical
    public static ServiciuMedicalDTO toDTO(ServiciuMedical serviciu) {
        return new ServiciuMedicalDTO(
                serviciu.getIdServiciuMedical(),
                serviciu.getDenumire(),
                serviciu.getDurataMinute(),
                serviciu.getTarif().valoare(),
                serviciu.getTarif().moneda().getCurrencyCode(),
                serviciu.isActiv()
        );
    }

    // Mapare Utilizator
    public static UtilizatorDTO toDTO(Utilizator utilizator) {
        return new UtilizatorDTO(
                utilizator.getIdUtilizator(),
                utilizator.getNume(),
                utilizator.getPrenume(),
                utilizator.getEmail().valoare(),
                utilizator.isActiv(),
                determinaRol(utilizator)
        );
    }

    // Mapare Pacient
    public static PacientDTO toDTO(Pacient pacient) {
        return new PacientDTO(
                pacient.getIdUtilizator(),
                pacient.getNume(),
                pacient.getPrenume(),
                pacient.getEmail().valoare(),
                pacient.getTelefon(),
                pacient.isActiv()
        );
    }

    // Mapare Medic
    public static MedicDTO toDTO(Medic medic) {
        return new MedicDTO(
                medic.getIdUtilizator(),
                medic.getNume(),
                medic.getPrenume(),
                medic.getEmail().valoare(),
                medic.getSpecializare(),
                medic.isActiv()
        );
    }

    // Mapare Programare
    public static ProgramareDTO toDTO(Programare programare) {
        return new ProgramareDTO(
                programare.getIdProgramare(),
                programare.getIdPacient(),
                programare.getIdMedic(),
                programare.getIdCabinet(),
                programare.getIdServiciuMedical(),
                programare.getInterval().inceput(),
                programare.getInterval().sfarsit(),
                programare.getTarifRezervat().valoare(),
                programare.getTarifRezervat().moneda().getCurrencyCode(),
                programare.getStatus().name()
        );
    }

    // Mapare Consultatie
    public static ConsultatieDTO toDTO(Consultatie consultatie) {
        return new ConsultatieDTO(
                consultatie.getIdConsultatie(),
                consultatie.getIdProgramare(),
                consultatie.getDataConsultatiei(),
                consultatie.getDiagnostic(),
                consultatie.getTratament()
        );
    }

    // Mapare ProgramLucruMedic
    public static ProgramLucruMedicDTO toDTO(ProgramLucruMedic program) {
        return new ProgramLucruMedicDTO(
                program.getIdProgramLucru(),
                program.getIdMedic(),
                program.getIdCabinet(),
                program.getInterval().inceput(),
                program.getInterval().sfarsit()
        );
    }

    // Mapare PerioadaIndisponibilitate
    public static PerioadaIndisponibilitateDTO toDTO(
            PerioadaIndisponibilitate perioada
    ) {
        return new PerioadaIndisponibilitateDTO(
                perioada.getIdIndisponibilitate(),
                perioada.getIdMedic(),
                perioada.getIdCabinet(),
                perioada.getInterval().inceput(),
                perioada.getInterval().sfarsit(),
                perioada.getMotiv()
        );
    }

    // Determinarea rolului utilizatorului
    private static String determinaRol(Utilizator utilizator) {
        if (utilizator instanceof Pacient) {
            return "PACIENT";
        }

        if (utilizator instanceof Medic) {
            return "MEDIC";
        }

        if (utilizator instanceof Administrator) {
            return "ADMINISTRATOR";
        }

        throw new IllegalArgumentException(
                "Tip de utilizator necunoscut."
        );
    }
}