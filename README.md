# Purpose

This repositories showcases an incompatibility between the openapi generator 7.17.0 and spring boot 4.0.0 with jackson 3. The problem arises with properties following the pattern `xYz` - when it starts with a lower case followed by an upper case.


# Quickstart

* Clone this repo
* `./gradlew :bootRun`
* goto <http://localhost:8080/swagger-ui/index.html> 
* Fire a request. Alternatively just `curl -X 'POST' 'http://localhost:8080/api/v4/sample' -H 'Content-Type: application/json' -d '{"id": "string", "v_currency_type": "string"}'`

Expected result:

`{"timestamp":"2025-11-28T07:26:52.176Z","status":400,"error":"Bad Request","path":"/api/v4/sample"}`

and in the logs you should see something along the line:

```
2025-11-28T07:58:02.299+01:00  WARN 49559 --- [demo] [nio-8080-exec-1] .w.s.m.s.DefaultHandlerExceptionResolver : Resolved [org.springframework.web.bind.MethodArgumentNotValidException: Validation failed for argument [0] in public org.springframework.http.ResponseEntity<java.lang.Void> com.example.demo.FinancialServicesApi.saveFinancialData(com.acme.financials.service.api.demo.model.FinancialDataRequest): [Field error in object 'financialDataRequest' on field 'vCurrencyType': rejected value [null]; codes [NotNull.financialDataRequest.vCurrencyType,NotNull.vCurrencyType,NotNull.java.lang.String,NotNull]; arguments [org.springframework.context.support.DefaultMessageSourceResolvable: codes [financialDataRequest.vCurrencyType,vCurrencyType]; arguments []; default message [vCurrencyType]]; default message [must not be null]] ]
```

# <TLDR>

This repositories showcases an incompatibility between the openapi generator 7.17.0 and spring boot 4.0.0 with jackson 3. The problem arises with properties following the pattern `xYz` - when it starts with a lower case followed by an upper case.

Given the following OpenApi definition:

```yaml
...
components:
  schemas:
    FinancialDataRequest:
      title: FinancialDataRequest
      type: object
      properties:
...
        v_currency_type:
          type: string
      required:
        - v_currency_type
        ....
```

the `openapi-generator` will produce the following Java class:

```java
...
public class FinancialDataRequest {
    ...
    private String vCurrencyType;
    ....
    @NotNull 
    @Schema(name = "v_currency_type", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonProperty("v_currency_type")
    public String getvCurrencyType() {
    return vCurrencyType;
    }

    public void setvCurrencyType(String vCurrencyType) {
    this.vCurrencyType = vCurrencyType;
    }
    ...
```

i.e it generates `getvCurrencyType` with a lowercase `v`. However, when a request with a json payload with the fiel `v_currency_type` hits the server, jackson looks for `getVCurrencyType` - i.e with an uppercase `V` leading the to the error "...Field error in object 'financialDataRequest' on field 'vCurrencyType'..."

For testing purpose you can exchange all lines with `// Spring Boot 4.x` for their counterpart `// Spring Boot 3.x` and verify that it works just fine with spring boot 3 and jackson 2.

## Culprit


It's unclear who of the two is right / wrong (and in the end **it doesn't matter**). Both claim adhering to the java bean specification (<https://pages.di.unipi.it/corradini/Didattica/AP-24/DOCS/JavaBeans-Specification-beans.101.pdf>). Chapter 8.8 tells:

> Thus when we extract a property or event name from the middle of an existing Java name, we
> normally convert the first character to lower case. However to support the occasional use of all
> upper-case names, we check if the first two characters of the name are both upper case and if
> so leave it alone. So for example,
> “FooBah” becomes “fooBah”
> “Z” becomes “z”
> “URL” becomes “URL”
> We provide a method Introspector.decapitalize which implements this conversion rule

Hence it's not clearly define what should happen with properties following the pattern of a lowercase followed by an uppdecase letter like xYz. 

The `openapi-generator` had a change in 2019 where this behavior was changed (<https://github.com/OpenAPITools/openapi-generator/pull/2095/files#diff-a98cba8ecadaf5a662edc508aa5857972339552ec6bd6e4216680c7c6070e643>). Already back then, the PR had a comment questioning the impact of the change:

> I think this may impact how users are currently consuming the Java client SDK but let's see if we hear any feedback to have an option to retain the old behavior.


Probably there was no to little feedback since this is a very uncommon scenario. Most pople can just adopt a better variable name avoiding the `xYz` pattern. However, sometimes you can't (think about legacy migration projects etc.)

Probably the best would be the introduction of a new `configOptions` allowing the user  the choose which behavior is wanted.