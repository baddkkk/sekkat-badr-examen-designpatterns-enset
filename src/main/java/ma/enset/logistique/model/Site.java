package ma.enset.logistique.model;


public class Site {

    public enum TypeSite {
        DEPOT, CENTRE_DE_TRI, POINT_RELAIS
    }

    private final String code;
    private final String nom;
    private final TypeSite type;

    public Site(String code, String nom, TypeSite type) {
        if (code == null || code.isBlank()) throw new IllegalArgumentException("Le code du site est obligatoire.");
        if (nom == null || nom.isBlank())   throw new IllegalArgumentException("Le nom du site est obligatoire.");
        if (type == null)                   throw new IllegalArgumentException("Le type du site est obligatoire.");
        this.code = code;
        this.nom  = nom;
        this.type = type;
    }

    public String getCode()     { return code; }
    public String getNom()      { return nom;  }
    public TypeSite getType()   { return type; }

    @Override
    public String toString() {
        return String.format("Site{code='%s', nom='%s', type=%s}", code, nom, type);
    }
}
