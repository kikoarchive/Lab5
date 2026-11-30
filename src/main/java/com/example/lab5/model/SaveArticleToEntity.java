package com.example.lab5.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SaveArticleToEntity(
        String title_of_the_article,
        String author_set,
        String year_of_publication,
        String name_journal,
        String total_volume_of_printed_sheets,
        String language,
        String published_in_ukraine,
        String published_abroad,
        String specialized,
        String doi,
        String issn,
        String eissn,
        String isbn,
        String volume,
        String issue,
        String first_page,
        String last_page,
        String publication_date,
        String city,
        String country,
        String publisher,
        String publication_type,
        String journal_url,
        String article_url,
        String keywords,
        String abstract_text,
        String udc,
        String author_count,
        String indexed_in_scopus,
        String indexed_in_web_of_science,
        String scopus_quartile,
        String wos_quartile,
        String impact_factor,
        String open_access,
        String corresponding_author,
        String affiliation) {

    public SaveArticleToEntity {
        title_of_the_article = normalize(title_of_the_article, "");
        author_set = normalize(author_set, "");
        year_of_publication = normalize(year_of_publication, "0");
        name_journal = normalize(name_journal, "");
        total_volume_of_printed_sheets = normalize(total_volume_of_printed_sheets, "0");
        language = normalize(language, "");
        published_in_ukraine = normalize(published_in_ukraine, "0");
        published_abroad = normalize(published_abroad, "0");
        specialized = normalize(specialized, "");
        doi = normalize(doi, "");
        issn = normalize(issn, "");
        eissn = normalize(eissn, "");
        isbn = normalize(isbn, "");
        volume = normalize(volume, "0");
        issue = normalize(issue, "0");
        first_page = normalize(first_page, "0");
        last_page = normalize(last_page, "0");
        publication_date = normalize(publication_date, "");
        city = normalize(city, "");
        country = normalize(country, "");
        publisher = normalize(publisher, "");
        publication_type = normalize(publication_type, "");
        journal_url = normalize(journal_url, "");
        article_url = normalize(article_url, "");
        keywords = normalize(keywords, "");
        abstract_text = normalize(abstract_text, "");
        udc = normalize(udc, "");
        author_count = normalize(author_count, "0");
        indexed_in_scopus = normalize(indexed_in_scopus, "0");
        indexed_in_web_of_science = normalize(indexed_in_web_of_science, "0");
        scopus_quartile = normalize(scopus_quartile, "");
        wos_quartile = normalize(wos_quartile, "");
        impact_factor = normalize(impact_factor, "0");
        open_access = normalize(open_access, "0");
        corresponding_author = normalize(corresponding_author, "");
        affiliation = normalize(affiliation, "");
    }

    private static String normalize(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
