package core.mapper;

public interface Mapper<To, From> {
    To toMap(From rawData);
    From fromMap(To data);
}
