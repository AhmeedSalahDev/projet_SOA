// service Notes : appel du service Calcul via le proxy généré par wsimport
ICalculWS proxy = new CalculService(URI.create(wsdl).toURL()).getCalculPort();

DemandeScore d = new DemandeScore();          // classes générées depuis le XSD
d.setTypeOffre("STAGE");
d.getCritere().add(critere("JAVA", 35, 80.0, false));
d.getBonus().add(5.0);

try {
    ResultatScore r = proxy.calculerScore(d);        // appel « local »
} catch (CriteresInvalidesException_Exception e) {   // SOAP Fault typée
    throw new ApiException(422, "Le service Calcul a refusé les critères : " + e.getMessage());
}
