package com.user.data.service.userrepository.service;

import com.user.data.service.userrepository.model.User;
import com.user.data.service.userrepository.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import javax.transaction.Transactional;
import java.util.List;

@Service
public class UserService {

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private UserRepository userRepository;
    @Transactional
    public User findByEmailId(String emailaddress){
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<User> cq = cb.createQuery(User.class);
        Root<User> model = cq.from(User.class);
        cq.where(cb.equal(model.get("emailaddress"), emailaddress));
        TypedQuery<User> q = em.createQuery(cq);
        return q.getSingleResult();
    }

    @Transactional
    public List<User> findAll(){
        return (List<User>) userRepository.findAll();
    }
}
