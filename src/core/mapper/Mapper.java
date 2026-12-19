package core.mapper;

public interface Mapper<To, From> {
    To from(From rawData);
    From to(To data);
}
