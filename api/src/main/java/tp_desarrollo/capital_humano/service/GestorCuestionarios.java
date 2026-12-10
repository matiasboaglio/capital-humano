package tp_desarrollo.capital_humano.service;

import java.time.*;
import java.util.*;
import java.security.SecureRandom;
import java.math.BigDecimal;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import tp_desarrollo.capital_humano.domain.*;
import tp_desarrollo.capital_humano.dto.*;
import tp_desarrollo.capital_humano.enums.TipoDocumento;
import tp_desarrollo.capital_humano.repository.*;
import tp_desarrollo.capital_humano.patrones.Observable;

@Service
@RequiredArgsConstructor
public class GestorCuestionarios extends Observable {

    private final CuestionarioDAO cuestionarioDAO;
    private final BloqueCuestionarioDAO bloqueCuestionarioDAO;
    private final RespuestaCandidatoDAO respuestaCandidatoDAO;
    private final GestorResultadosCuestionario gestorResultadosCuestionario;
    private final GestorCandidatos gestorCandidatos;
    private final GestorFunciones gestorFunciones;
    private final GestorOpciones gestorOpciones;

    private final SecureRandom azar = new SecureRandom();

    @Value("${app.cuestionario.bloque:5}")
    private int preguntasPorBloque = 5;

    @Value("${app.cuestionario.minutos:60}")
    private int minutos = 60;

    @Value("${app.cuestionario.dias:7}")
    private int dias = 7;

    @Value("${app.cuestionario.accesos:5}")
    private int maxAccesos = 5;

    private record FactorEvaluable(
            Factor factor,
            BigDecimal minimo,
            List<Pregunta> preguntas
    ) {}

    private boolean abierto(Cuestionario c) {
        return c.getEstado() instanceof EstadoActivo
                || c.getEstado() instanceof EstadoEnProceso;
    }

    private String clave() {

        String letras = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String numeros = "0123456789";
        String todos = letras + numeros;

        String clave;

        do {

            List<Character> caracteres = new ArrayList<>();

            caracteres.add(letras.charAt(azar.nextInt(letras.length())));
            caracteres.add(numeros.charAt(azar.nextInt(numeros.length())));

            while (caracteres.size() < 8) {
                caracteres.add(todos.charAt(azar.nextInt(todos.length())));
            }

            Collections.shuffle(caracteres, azar);

            StringBuilder b = new StringBuilder();
            caracteres.forEach(b::append);

            clave = b.toString();

        } while (cuestionarioDAO.findByClaveCuestionario(clave).isPresent());

        return clave;
    }

    private List<FactorEvaluable> modelo(Funcion f) {

        List<FactorEvaluable> modelo = new ArrayList<>();

        if (f.getCompetencias().isEmpty()) {
            throw new IllegalArgumentException("El puesto no tiene competencias");
        }

        for (var fc : f.getCompetencias()) {

            Competencia c = fc.getCompetencia();

            int antes = modelo.size();

            if (!c.isEliminado()) {

                for (Factor factor : c.getFactores()) {

                    if (factor.isEliminado()) {
                        continue;
                    }

                    List<Pregunta> preguntas = factor.getPreguntas().stream()
                            .filter(p -> !p.isEliminado() &&
                                    p.getOpcionesRespuesta().stream()
                                            .filter(o -> !o.isEliminado())
                                            .count() >= 2 &&
                                    p.getOpcionesRespuesta().stream()
                                            .filter(o -> !o.isEliminado())
                                            .allMatch(o -> o.getPuntaje() != null
                                                    && o.getPuntaje().signum() >= 0) &&
                                    p.getOpcionesRespuesta().stream()
                                            .filter(o -> !o.isEliminado())
                                            .map(OpcionRespuesta::getPuntaje)
                                            .reduce(BigDecimal.ZERO, BigDecimal::add)
                                            .compareTo(BigDecimal.TEN) == 0)
                            .toList();

                    if (preguntas.size() >= 2) {
                        modelo.add(new FactorEvaluable(
                                factor,
                                fc.getPonderacion(),
                                preguntas
                        ));
                    }
                }
            }

            if (antes == modelo.size()) {
                throw new IllegalArgumentException(
                        "Competencia no evaluable: " + c.getNombre()
                );
            }
        }

        return modelo;
    }

    @Transactional
    public EvaluacionResultadoDTO evaluar(EvaluacionFuncionCandidatosDTO dto) {

        if (dto.idCandidatos() == null || dto.idCandidatos().isEmpty()) {
            throw new IllegalArgumentException("Seleccione candidatos");
        }

        if (preguntasPorBloque < 1 || minutos < 1 || dias < 1 || maxAccesos < 1) {
            throw new IllegalStateException("Configuración de cuestionario inválida");
        }

        Funcion funcion = gestorFunciones.buscarPorId(dto.idFuncion());

        List<FactorEvaluable> modelo = modelo(funcion);

        actualizarEstados();

        List<Candidato> candidatos = dto.idCandidatos().stream()
                .sorted()
                .map(gestorCandidatos::buscarEntidad)
                .toList();

        List<String> ocupados = new ArrayList<>();

        for (Candidato c : candidatos) {

            for (Cuestionario q : cuestionarioDAO.findByCandidato_IdCandidato(c.getIdCandidato())) {

                if (abierto(q)) {
                    ocupados.add(c.getApellido() + " " + c.getNombre());
                }
            }
        }

        if (!ocupados.isEmpty()) {
            throw new IllegalArgumentException(
                    "Candidatos con cuestionario activo/en proceso: "
                            + String.join(", ", ocupados)
            );
        }

        String idEvaluacion = UUID.randomUUID().toString();

        List<CandidatoClaveDTO> claves = new ArrayList<>();

        for (Candidato c : candidatos) {

            Cuestionario q = new Cuestionario();

            q.setCandidato(c);
            q.setFuncion(funcion);
            q.setClaveCuestionario(clave());
            q.setIdEvaluacion(idEvaluacion);
            q.setEstado(new EstadoActivo());
            q.setFechaEstado(LocalDate.now());
            q.setFechaHoraEstado(LocalDateTime.now());
            q.setFechaFin(LocalDate.now().plusDays(dias));
            q.setCantidadAccesos(0);
            q.setPreguntasPorBloque(preguntasPorBloque);
            q.setPreguntasPorFactor(2);
            q.setTiempoLimite(minutos);

            q = cuestionarioDAO.saveAndFlush(q);

            crearBloques(q, modelo);

            claves.add(gestorCandidatos.toCandidatoClaveDTO(c, q));
        }

        return new EvaluacionResultadoDTO(idEvaluacion, funcion.getNombre(), claves);
    }

    private void crearBloques(Cuestionario q, List<FactorEvaluable> modelo) {

        List<RespuestaCandidato> respuestas = new ArrayList<>();

        for (var f : modelo) {

            List<Pregunta> preguntas = new ArrayList<>(f.preguntas());

            Collections.shuffle(preguntas, azar);

            for (Pregunta p : preguntas.subList(0, 2)) {

                RespuestaCandidato r = new RespuestaCandidato();

                r.setIdCuestionario(q.getIdCuestionario());
                r.setPregunta(p);
                r.setEnunciadoModelo(p.getEnunciado());
                r.setOpcionesModelo(ModeloPregunta.copiar(p));
                r.setIdFactorModelo(f.factor().getIdFactor());
                r.setIdCompetenciaModelo(f.factor().getCompetencia().getIdCompetencia());
                r.setMinimoModelo(f.minimo());

                respuestas.add(r);
            }
        }

        Collections.shuffle(respuestas, azar);

        BloqueCuestionario b = null;

        for (int i = 0; i < respuestas.size(); i++) {

            if (i % preguntasPorBloque == 0) {

                b = new BloqueCuestionario();

                b.setCuestionario(q);
                b.setNroBloque(i / preguntasPorBloque + 1);

                b = bloqueCuestionarioDAO.saveAndFlush(b);

                q.getBloques().add(b);
            }

            RespuestaCandidato r = respuestas.get(i);

            r.setNroBloque(b.getNroBloque());
            r.setOrdenPregunta(i);
            r.setBloque(b);

            RespuestaCandidato guardada = respuestaCandidatoDAO.save(r);

            b.getRespuestaCandidatos().add(guardada);
        }
    }

    private boolean expirarSiCorresponde(Cuestionario c) {

        if (!abierto(c)) {
            return false;
        }

        boolean vencido = c.getEstado() instanceof EstadoActivo
                && c.getFechaFin() != null
                && LocalDate.now().isAfter(c.getFechaFin());

        if (c.getEstado() instanceof EstadoEnProceso
                && c.getFechaInicio() != null
                && c.getHoraInicio() != null) {

            vencido |= LocalDateTime.now().isAfter(
                    LocalDateTime.of(c.getFechaInicio(), c.getHoraInicio())
                            .plusMinutes(c.getTiempoLimite())
            );
        }

        if (vencido) {
            c.getEstado().expirar(c);
        }

        return vencido;
    }

    @Transactional(noRollbackFor = IllegalStateException.class)
    public Optional<String> autenticar( TipoDocumento tipo, String documento, String clave) {

        Optional<String> encontrado = cuestionarioDAO.idPorCredenciales(
                tipo.name(),
                documento,
                clave
        );

        if (encontrado.isPresent()) {

            Cuestionario q = bloquear(encontrado.get());

            if (q.getCandidato().isEliminado()) {
                return Optional.empty();
            }

            if (q.getCantidadAccesos() >= maxAccesos
                    && (abierto(q) || q.getEstado() instanceof EstadoIncompleto)) {
                    
                if (abierto(q)) {
                    q.setEstado(new EstadoIncompleto());
                    q.setFechaEstado(LocalDate.now());
                    q.setFechaHoraEstado(LocalDateTime.now());
                }
            
                throw new IllegalStateException(
                    "Se ha superado la cantidad de accesos permitidos");
            }

            if (expirarSiCorresponde(q) || !abierto(q)) {
                return Optional.empty();
            }

            q.setCantidadAccesos(q.getCantidadAccesos() + 1);
            q.setUltimoIngreso(LocalDate.now());

            return Optional.of(q.getIdCuestionario());
        }

        return Optional.empty();
    }

    private Cuestionario bloquear(String id) {

        return cuestionarioDAO.bloquearPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Cuestionario inexistente"));
    }

    @Transactional
    public CuestionarioActualDTO actual(String id, boolean comenzar) {

        Cuestionario q = bloquear(id);

        if (expirarSiCorresponde(q) || !abierto(q)) {

            return vista(
                    q,
                    q.getEstado() instanceof EstadoFinalizado
                            ? "Cuestionario completado con éxito"
                            : "El cuestionario no está disponible"
            );
        }

        if (q.getBloques().isEmpty()
                || respuestaCandidatoDAO.findByIdCuestionario(id).stream()
                .anyMatch(r -> r.getOpcionesModelo() == null)) {

            throw new IllegalStateException(
                    "El cuestionario no tiene un modelo válido. Consulte al consultor"
            );
        }

        if (comenzar && q.getEstado() instanceof EstadoActivo) {
            q.getEstado().ingresar(q);
        }

        return vista(
                q,
                "Lea las instrucciones. Una vez confirmado un bloque no podrá regresar. Responda todas las preguntas."
        );
    }

    private CuestionarioActualDTO vista(Cuestionario q, String mensaje) {

        BloqueCuestionario b = q.getEstado() instanceof EstadoEnProceso
                ? q.getBloques().stream()
                .filter(x -> !x.isCompletado())
                .min(Comparator.comparing(BloqueCuestionario::getNroBloque))
                .orElse(null)
                : null;

        List<PreguntaCuestionarioDTO> preguntas = b == null
                ? List.of()
                : respuestaCandidatoDAO.findByIdCuestionarioAndNroBloque(
                        q.getIdCuestionario(),
                        b.getNroBloque()
                ).stream()
                .sorted(Comparator.comparingInt(RespuestaCandidato::getOrdenPregunta))
                .map(r -> new PreguntaCuestionarioDTO(
                        r.getPregunta().getIdPregunta(),
                        r.getEnunciadoModelo(),
                        ModeloPregunta.opciones(r)
                ))
                .toList();

        return new CuestionarioActualDTO(
                q.getIdCuestionario(),
                q.getEstado().getCodigo(),
                b == null ? null : b.getNroBloque(),
                q.getBloques().size(),
                preguntas,
                mensaje
        );
    }

    @Transactional
    public CuestionarioActualDTO responder(String id, RespuestaBloqueDTO dto) {

        Cuestionario q = bloquear(id);

        if (expirarSiCorresponde(q) || !abierto(q)) {
            return vista(q, "El cuestionario no está disponible");
        }

        q.getEstado().responder(q);

        BloqueCuestionario b = q.getBloques().stream()
                .filter(x -> !x.isCompletado())
                .min(Comparator.comparing(BloqueCuestionario::getNroBloque))
                .orElseThrow();

        if (!Objects.equals(b.getNroBloque(), dto.nroBloque())) {
            throw new IllegalArgumentException("Solo puede responder el bloque actual");
        }

        List<RespuestaCandidato> respuestas =
                respuestaCandidatoDAO.findByIdCuestionarioAndNroBloque(id, b.getNroBloque());

        Set<String> ids = respuestas.stream()
                .map(r -> r.getPregunta().getIdPregunta())
                .collect(Collectors.toSet());

        if (dto.respuestas() == null || !ids.equals(dto.respuestas().keySet())) {
            throw new IllegalArgumentException(
                    "Responda todas las preguntas del bloque: " + ids
            );
        }

        for (var r : respuestas) {

            String op = dto.respuestas().get(r.getPregunta().getIdPregunta());

            ModeloPregunta.puntaje(r, op);

            r.setRespuesta(gestorOpciones.buscarHistorica(op));
            r.setFechaHoraRespuesta(LocalDateTime.now());
        }

        b.setCompletado(true);
        b.setFechaCompletado(LocalDateTime.now());

        if (q.getBloques().stream().allMatch(BloqueCuestionario::isCompletado)) {

            ResultadoCuestionario resultado = gestorResultadosCuestionario.calcular(
                    q,
                    respuestaCandidatoDAO.findByIdCuestionario(id)
            );

            q.setResultadoCuestionario(
                    gestorResultadosCuestionario.guardar(resultado)
            );

            q.getEstado().finalizar(q);

            return vista(q, "Cuestionario completado con éxito");
        }

        return vista(q, "Bloque guardado");
    }

    @Transactional(readOnly = true)
    public List<EvaluacionResumenDTO> evaluaciones(String idFuncion) {

        return cuestionarioDAO.findByFuncion_IdFuncion(idFuncion).stream()
                .filter(q -> q.getIdEvaluacion() != null)
                .filter(q -> !(q.getEstado() instanceof EstadoEliminado))
                .collect(Collectors.groupingBy(Cuestionario::getIdEvaluacion))
                .entrySet().stream()
                .map(e -> {
                    List<Cuestionario> lista = e.getValue();

                    long completos = lista.stream()
                            .filter(q -> q.getEstado() instanceof EstadoFinalizado)
                            .count();

                    String primerCandidato = lista.stream()
                            .map(q -> q.getCandidato().getApellido() + " " +
                                      q.getCandidato().getNombre())
                            .sorted()
                            .findFirst()
                            .orElse("");

                    return new EvaluacionResumenDTO(
                            e.getKey(),
                            lista.getFirst().getFechaFin(),
                            lista.size(),
                            completos,
                            primerCandidato
                    );
                })
                .sorted(Comparator.comparing(
                        EvaluacionResumenDTO::fechaVencimiento,
                        Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(EvaluacionResumenDTO::primerCandidato)
                        .thenComparing(EvaluacionResumenDTO::idEvaluacion))
                .toList();
    }

    @Transactional(readOnly = true)
    public EvaluacionResultadoDTO datosEvaluacion(String id) {

        var lista = cuestionarioDAO.findByIdEvaluacion(id);

        if (lista.isEmpty()) {
            throw new IllegalArgumentException("Evaluación inexistente");
        }

        return new EvaluacionResultadoDTO(
                id,
                lista.getFirst().getFuncion().getNombre(),
                lista.stream()
                        .map(q -> gestorCandidatos.toCandidatoClaveDTO(q.getCandidato(), q))
                        .toList()
        );
    }

    @Transactional
    public List<MeritoCandidatoDTO> merito(String idFuncion, List<String> evaluaciones) {

        if (evaluaciones == null || evaluaciones.isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe seleccionar al menos una evaluación");
        }

        actualizarEstados();

        List<MeritoCandidatoDTO> filas = new ArrayList<>();

        for (Cuestionario q : cuestionarioDAO.findByFuncion_IdFuncion(idFuncion)) {

            if (!evaluaciones.contains(q.getIdEvaluacion())) {
                continue;
            }

            if (q.getEstado() instanceof EstadoEliminado) {
                continue;
            }

            Candidato c = q.getCandidato();
            ResultadoCuestionario r = q.getResultadoCuestionario();

            boolean completo = q.getEstado() instanceof EstadoFinalizado;

            String grupo = completo && r != null
                    ? (r.isCumpleMinimos()
                    ? "ORDEN DE MÉRITO"
                    : "COMPLETO SIN MÍNIMOS")
                    : q.getEstado().getCodigo();

            filas.add(new MeritoCandidatoDTO(
                    q.getIdEvaluacion(),
                    c.getIdCandidato(),
                    c.getTipoDocumento().name(),
                    c.getNumeroDocumento(),
                    c.getApellido(),
                    c.getNombre(),
                    completo ? "COMPLETO" : q.getEstado().getCodigo(),
                    completo && r != null ? r.getPuntajeObtenido() : null,
                    grupo,
                    q.getFechaInicio(),
                    q.getFechaHoraFin(),
                    q.getUltimoIngreso(),
                    q.getCantidadAccesos()
            ));
        }

        return filas.stream()
                .sorted(
                        Comparator.comparingInt(
                                        (MeritoCandidatoDTO m) ->
                                                m.grupo().equals("ORDEN DE MÉRITO") ? 0 : 1
                                )
                                .thenComparing(MeritoCandidatoDTO::grupo)
                                .thenComparing(
                                        MeritoCandidatoDTO::puntaje,
                                        Comparator.nullsLast(Comparator.reverseOrder())
                                )
                                .thenComparing(MeritoCandidatoDTO::apellido)
                                .thenComparing(MeritoCandidatoDTO::nombre)
                )
                .toList();
    }

    @Transactional
    public void actualizarEstados() {

        for (String id : cuestionarioDAO.idsAbiertos()) {
            expirarSiCorresponde(bloquear(id));
        }
    }

    @Transactional
    public List<FuncionCandidatosCompletosDTO> puestosMerito(
            FuncionCodigoNombreEmpresaDTO filtro
    ) {
        actualizarEstados();

        return gestorFunciones.buscar(filtro).stream()
                .map(f -> {

                    var lista = cuestionarioDAO.findByFuncion_IdFuncion(f.idFuncion())
                            .stream()
                            .filter(q -> !(q.getEstado() instanceof EstadoEliminado))
                            .toList();

                    return new FuncionCandidatosCompletosDTO(
                            f.idFuncion(),
                            f.codigo(),
                            f.nombre(),
                            f.empresa(),
                            lista.stream()
                                    .map(q -> q.getCandidato().getIdCandidato())
                                    .distinct()
                                    .count(),
                            lista.stream()
                                    .filter(q -> q.getEstado() instanceof EstadoFinalizado)
                                    .count()
                    );
                })
                .toList();
    }

    @Transactional
    public void validarEvaluacion(EvaluacionFuncionCandidatosDTO dto) {

        if (dto.idCandidatos() == null || dto.idCandidatos().isEmpty()) {
            throw new IllegalArgumentException("Seleccione candidatos");
        }

        modelo(gestorFunciones.buscarPorId(dto.idFuncion()));

        actualizarEstados();

        List<String> ocupados = new ArrayList<>();

        for (String id : dto.idCandidatos()) {
            Candidato c = gestorCandidatos.buscarEntidad(id);

            if (cuestionarioDAO.findByCandidato_IdCandidato(id)
                    .stream()
                    .anyMatch(this::abierto)) {

                ocupados.add(c.getApellido() + " " + c.getNombre());
            }
        }

        if (!ocupados.isEmpty()) {
            throw new IllegalArgumentException(
                    "Candidatos con cuestionario activo/en proceso: "
                            + String.join(", ", ocupados)
            );
        }
    }
}